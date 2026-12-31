"""Enviar y copiar señales (antes en trading.py, fase 228)."""
from __future__ import annotations

import base64
import hashlib
import hmac
import json
import math
import os
import re
import time
import uuid
from datetime import datetime, timedelta, timezone
from typing import Any, Literal
from urllib.parse import urlparse

import httpx
from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from fastapi import APIRouter, Body, Depends, Header, HTTPException, Query, Request
from fastapi.responses import JSONResponse
from pydantic import BaseModel, Field
from sqlalchemy import Boolean, DateTime, Float, Integer, String, Text, UniqueConstraint
from sqlalchemy.orm import Mapped, mapped_column
from sqlalchemy import select


from .models import Base, ahora
from .security import exigir_token
from .trading import (
    EJECUCION_REAL_PERMITIDA, OrdenIn, TradingOrden,
    TradingPosicion, _auditar, _config, _exchange, _orden,
    EXCHANGES, cifrar_credencial, evaluar_riesgo,
)

# Fase 70: Enviar y copiar señales.
# - Proveedores autorizados crean señales LONG/SHORT validadas y con
#   vencimiento; se aprueban/rechazan/cancelan y caducan solas (perezoso).
# - Copiar una señal NUNCA crea una orden real: como máximo una solicitud
#   paper pendiente (sujeta al motor de riesgo) o un registro bloqueado.
# - Distribuir a telegram/webhook/api NO simula envíos: sin conector real
#   configurado cada intento queda "no_enviado" con su motivo.
# - Secretos de destino cifrados con cifrar_credencial (AES-256-GCM);
#   nunca se devuelven ni entran en historial/auditoría.
# El POST /signals informativo de la fase 52 se conserva; la creación de
# señales persistentes va en POST /signals/crear (alias /create).
# ---------------------------------------------------------------------------

class SenalProveedor(Base):
    __tablename__ = "senal_proveedores"
    id: Mapped[str] = mapped_column(String(80), primary_key=True)
    nombre: Mapped[str] = mapped_column(String(160), unique=True, index=True)
    descripcion: Mapped[str] = mapped_column(Text, default="")
    autorizado: Mapped[bool] = mapped_column(Boolean, default=False)
    activo: Mapped[bool] = mapped_column(Boolean, default=True)
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)
    actualizado_en: Mapped[datetime] = mapped_column(
        DateTime(timezone=True), default=ahora, onupdate=ahora)


class SenalDestino(Base):
    __tablename__ = "senal_destinos"
    id: Mapped[str] = mapped_column(String(80), primary_key=True)
    nombre: Mapped[str] = mapped_column(String(160), unique=True, index=True)
    tipo: Mapped[str] = mapped_column(String(20))  # telegram|webhook|api
    destino: Mapped[str] = mapped_column(String(1000))  # chat_id o URL, sin secreto
    secreto_cifrado: Mapped[str | None] = mapped_column(Text, nullable=True)
    secreto_ultimos4: Mapped[str] = mapped_column(String(8), default="")
    activo: Mapped[bool] = mapped_column(Boolean, default=True)
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)
    actualizado_en: Mapped[datetime] = mapped_column(
        DateTime(timezone=True), default=ahora, onupdate=ahora)


class SenalTrading(Base):
    __tablename__ = "senal_senales"
    __table_args__ = (UniqueConstraint("clave_idempotencia",
                                       name="uq_senal_idempotencia"),)
    id: Mapped[str] = mapped_column(String(80), primary_key=True)
    clave_idempotencia: Mapped[str] = mapped_column(String(120), index=True)
    huella: Mapped[str] = mapped_column(String(64), default="")
    proveedor_id: Mapped[str] = mapped_column(String(80), index=True)
    simbolo: Mapped[str] = mapped_column(String(30), index=True)
    direccion: Mapped[str] = mapped_column(String(10))  # LONG|SHORT
    mercado: Mapped[str] = mapped_column(String(20), default="futuros")
    exchange: Mapped[str] = mapped_column(String(30), default="binance")
    entrada: Mapped[float] = mapped_column(Float)
    stop_loss: Mapped[float] = mapped_column(Float)
    take_profits: Mapped[str] = mapped_column(Text, default="[]")  # JSON [float]
    apalancamiento: Mapped[int] = mapped_column(Integer, default=1)
    riesgo_pct: Mapped[float] = mapped_column(Float, default=1)
    nota: Mapped[str] = mapped_column(Text, default="")
    estado: Mapped[str] = mapped_column(
        String(30), default="pendiente", index=True)
    # pendiente|aprobada|rechazada|cancelada|vencida
    motivo_estado: Mapped[str] = mapped_column(Text, default="")
    vence_en: Mapped[datetime] = mapped_column(DateTime(timezone=True))
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)
    actualizado_en: Mapped[datetime] = mapped_column(
        DateTime(timezone=True), default=ahora, onupdate=ahora)


class SenalEnvio(Base):
    __tablename__ = "senal_envios"
    __table_args__ = (UniqueConstraint("senal_id", "destino_id",
                                       name="uq_senal_envio_destino"),)
    id: Mapped[str] = mapped_column(String(80), primary_key=True)
    senal_id: Mapped[str] = mapped_column(String(80), index=True)
    destino_id: Mapped[str] = mapped_column(String(80), index=True)
    destino_nombre: Mapped[str] = mapped_column(String(160), default="")
    tipo: Mapped[str] = mapped_column(String(20))
    estado: Mapped[str] = mapped_column(String(30), default="no_enviado")
    motivo: Mapped[str] = mapped_column(Text, default="")
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)


class SenalHistorial(Base):
    __tablename__ = "senal_historial"
    id: Mapped[int] = mapped_column(primary_key=True)
    senal_id: Mapped[str | None] = mapped_column(String(80), nullable=True, index=True)
    entidad: Mapped[str] = mapped_column(String(30), index=True)
    entidad_id: Mapped[str] = mapped_column(String(80), index=True)
    evento: Mapped[str] = mapped_column(String(60), index=True)
    detalle: Mapped[str] = mapped_column(Text, default="")  # nunca secretos
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)


class ProveedorIn(BaseModel):
    id: str | None = Field(default=None, max_length=80)
    nombre: str = Field(min_length=1, max_length=160)
    descripcion: str = Field(default="", max_length=1000)
    autorizado: bool = False
    activo: bool = True


class ProveedorActualizarIn(BaseModel):
    nombre: str | None = Field(default=None, min_length=1, max_length=160)
    descripcion: str | None = Field(default=None, max_length=1000)
    autorizado: bool | None = None
    activo: bool | None = None


class DestinoIn(BaseModel):
    id: str | None = Field(default=None, max_length=80)
    nombre: str = Field(min_length=1, max_length=160)
    tipo: Literal["telegram", "webhook", "api"]
    destino: str = Field(min_length=1, max_length=1000)
    secreto: str | None = Field(default=None, max_length=512)
    activo: bool = True


class DestinoActualizarIn(BaseModel):
    nombre: str | None = Field(default=None, min_length=1, max_length=160)
    tipo: Literal["telegram", "webhook", "api"] | None = None
    destino: str | None = Field(default=None, min_length=1, max_length=1000)
    secreto: str | None = Field(default=None, max_length=512)
    borrar_secreto: bool = False
    activo: bool | None = None


class SenalCrearIn(BaseModel):
    clave_idempotencia: str | None = Field(default=None, min_length=8,
                                           max_length=120)
    proveedor_id: str = Field(min_length=1, max_length=80)
    simbolo: str = Field(min_length=2, max_length=30)
    direccion: Literal["LONG", "SHORT"]
    mercado: Literal["spot", "futuros", "margen"] = "futuros"
    exchange: str = "binance"
    entrada: float = Field(gt=0)
    stop_loss: float = Field(gt=0)
    take_profits: list[float] = Field(min_length=1, max_length=10)
    apalancamiento: int = Field(default=1, ge=1, le=20)
    riesgo_pct: float = Field(default=1, gt=0, le=10)
    nota: str = Field(default="", max_length=1000)
    vence_en: datetime | None = None
    vigencia_minutos: int | None = Field(default=None, ge=1, le=43200)


class MotivoIn(BaseModel):
    motivo: str = Field(default="", max_length=1000)


class CopiaIn(BaseModel):
    modo: Literal["paper", "real"] = "paper"
    monto_usd: float = Field(default=100, gt=0)
    exchange: str | None = None
    clave_idempotencia: str | None = Field(default=None, min_length=8,
                                           max_length=120)


class DistribuirIn(BaseModel):
    destino_ids: list[str] | None = Field(default=None, max_length=100)


def _aware(dt: datetime | None) -> datetime | None:
    if dt is None:
        return None
    return dt if dt.tzinfo else dt.replace(tzinfo=timezone.utc)


def _hist(s, entidad: str, entidad_id: str, evento: str, detalle: str,
          senal_id: str | None = None) -> None:
    s.add(SenalHistorial(senal_id=senal_id, entidad=entidad,
                         entidad_id=entidad_id, evento=evento,
                         detalle=detalle[:1000]))
    _auditar(s, f"senal_{evento}"[:60], detalle)


def _proveedor_dict(p: SenalProveedor) -> dict:
    return {"id": p.id, "nombre": p.nombre, "descripcion": p.descripcion,
            "autorizado": p.autorizado, "activo": p.activo,
            "creado_en": _aware(p.creado_en).isoformat() if p.creado_en else None}


def _destino_dict(d: SenalDestino) -> dict:
    return {"id": d.id, "nombre": d.nombre, "tipo": d.tipo,
            "destino": d.destino, "activo": d.activo,
            "tiene_secreto": bool(d.secreto_cifrado),
            "secreto": ("····" + d.secreto_ultimos4) if d.secreto_cifrado else None,
            "conector_real": False,
            "nota_envio": "Sin conector real: los envíos quedan no_enviado, "
                          "nunca se simulan"}


def _senal_dict(x: SenalTrading) -> dict:
    tps = json.loads(x.take_profits or "[]")
    riesgo = abs(x.entrada - x.stop_loss)
    rr = (abs(tps[0] - x.entrada) / riesgo) if tps and riesgo else None
    vence = _aware(x.vence_en)
    return {"id": x.id, "proveedor_id": x.proveedor_id, "simbolo": x.simbolo,
            "direccion": x.direccion, "mercado": x.mercado,
            "exchange": x.exchange, "entrada": x.entrada,
            "stop_loss": x.stop_loss, "take_profits": tps,
            "apalancamiento": x.apalancamiento, "riesgo_pct": x.riesgo_pct,
            "ratio_riesgo_beneficio_tp1": round(rr, 4) if rr else None,
            "nota": x.nota, "estado": x.estado,
            "motivo_estado": x.motivo_estado,
            "vence_en": vence.isoformat() if vence else None,
            "creado_en": _aware(x.creado_en).isoformat() if x.creado_en else None,
            "ejecutable": x.estado == "aprobada" and bool(vence)
                          and vence > ahora(),
            "ejecucion_real": "BLOQUEADA"}


def _envio_dict(e: SenalEnvio) -> dict:
    return {"id": e.id, "senal_id": e.senal_id, "destino_id": e.destino_id,
            "destino_nombre": e.destino_nombre, "tipo": e.tipo,
            "estado": e.estado, "motivo": e.motivo,
            "creado_en": _aware(e.creado_en).isoformat() if e.creado_en else None}


def _expirar(s, x: SenalTrading) -> bool:
    if x.estado in ("pendiente", "aprobada") and _aware(x.vence_en) <= ahora():
        x.estado = "vencida"
        x.motivo_estado = "Venció sin ejecutarse"
        _hist(s, "senal", x.id, "vencida",
              f"{x.simbolo} {x.direccion} venció", senal_id=x.id)
        return True
    return False


def _slug(valor: str | None, prefijo: str) -> str:
    if not valor:
        return f"{prefijo}-{uuid.uuid4().hex[:16]}"
    limpio = valor.strip().lower()
    if not re.fullmatch(r"[a-z0-9][a-z0-9_-]{1,79}", limpio):
        raise HTTPException(422, "id: minúsculas, dígitos, - o _ (2-80)")
    return limpio


def _validar_destino(tipo: str, destino: str) -> str:
    destino = destino.strip()
    if tipo == "telegram":
        if not re.fullmatch(r"@?[A-Za-z0-9_-]{3,64}|-?\d{5,20}", destino):
            raise HTTPException(422, "Destino Telegram: @canal o chat_id numérico")
        return destino
    partes = urlparse(destino)
    local = partes.hostname in ("localhost", "127.0.0.1", "::1")
    if partes.scheme != "https" and not (local and partes.scheme == "http"):
        raise HTTPException(422, "Destino webhook/api: URL https "
                            "(http solo en localhost)")
    if not partes.hostname or partes.username or partes.password:
        raise HTTPException(422, "URL sin credenciales incrustadas; "
                            "el secreto va en el campo secreto (cifrado)")
    return destino


def _guardar_secreto_destino(d: SenalDestino, secreto: str | None) -> None:
    if secreto is None:
        return
    if len(secreto) < 4:
        raise HTTPException(422, "Secreto demasiado corto")
    # 503 si el servidor no tiene TRADING_MASTER_KEY: nunca en claro.
    d.secreto_cifrado = cifrar_credencial({"secreto": secreto})
    d.secreto_ultimos4 = secreto[-4:]


def _registrar_rutas_senales(router: APIRouter, sesion) -> None:
    # -- Proveedores (antes que /signals/{id} para no colisionar) ---------
    @router.get("/signals/providers")
    @router.get("/signals/proveedores")
    def listar_proveedores(s=Depends(sesion)):
        return {"proveedores": [_proveedor_dict(p) for p in s.scalars(
            select(SenalProveedor).order_by(SenalProveedor.nombre))]}

    @router.post("/signals/providers", status_code=201)
    @router.post("/signals/proveedores", status_code=201)
    def crear_proveedor(datos: ProveedorIn, s=Depends(sesion)):
        pid = _slug(datos.id, "prov")
        if s.get(SenalProveedor, pid):
            raise HTTPException(409, f"Proveedor ya existe: {pid}")
        if s.scalar(select(SenalProveedor).where(
                SenalProveedor.nombre == datos.nombre.strip())):
            raise HTTPException(409, "Ya hay un proveedor con ese nombre")
        p = SenalProveedor(id=pid, nombre=datos.nombre.strip(),
                           descripcion=datos.descripcion,
                           autorizado=datos.autorizado, activo=datos.activo)
        s.add(p)
        _hist(s, "proveedor", pid, "proveedor_creado",
              f"{p.nombre} autorizado={p.autorizado} activo={p.activo}")
        s.commit()
        return _proveedor_dict(p)

    @router.get("/signals/providers/{pid}")
    @router.get("/signals/proveedores/{pid}")
    def ver_proveedor(pid: str, s=Depends(sesion)):
        p = s.get(SenalProveedor, pid)
        if p is None:
            raise HTTPException(404, "Proveedor no encontrado")
        return _proveedor_dict(p)

    @router.put("/signals/providers/{pid}")
    @router.put("/signals/proveedores/{pid}")
    @router.patch("/signals/providers/{pid}")
    @router.patch("/signals/proveedores/{pid}")
    def actualizar_proveedor(pid: str, datos: ProveedorActualizarIn,
                             s=Depends(sesion)):
        p = s.get(SenalProveedor, pid)
        if p is None:
            raise HTTPException(404, "Proveedor no encontrado")
        if datos.nombre is not None:
            otro = s.scalar(select(SenalProveedor).where(
                SenalProveedor.nombre == datos.nombre.strip()))
            if otro and otro.id != pid:
                raise HTTPException(409, "Ya hay un proveedor con ese nombre")
            p.nombre = datos.nombre.strip()
        if datos.descripcion is not None:
            p.descripcion = datos.descripcion
        if datos.autorizado is not None:
            p.autorizado = datos.autorizado
        if datos.activo is not None:
            p.activo = datos.activo
        _hist(s, "proveedor", pid, "proveedor_actualizado",
              f"{p.nombre} autorizado={p.autorizado} activo={p.activo}")
        s.commit()
        return _proveedor_dict(p)

    @router.post("/signals/providers/{pid}/activate")
    @router.post("/signals/providers/{pid}/activar")
    @router.post("/signals/proveedores/{pid}/activate")
    @router.post("/signals/proveedores/{pid}/activar")
    def activar_proveedor(pid: str, s=Depends(sesion)):
        return _activar_proveedor(s, pid, True)

    @router.post("/signals/providers/{pid}/deactivate")
    @router.post("/signals/providers/{pid}/desactivar")
    @router.post("/signals/proveedores/{pid}/deactivate")
    @router.post("/signals/proveedores/{pid}/desactivar")
    def desactivar_proveedor(pid: str, s=Depends(sesion)):
        return _activar_proveedor(s, pid, False)

    def _activar_proveedor(s, pid: str, activo: bool):
        p = s.get(SenalProveedor, pid)
        if p is None:
            raise HTTPException(404, "Proveedor no encontrado")
        p.activo = activo
        _hist(s, "proveedor", pid,
              "proveedor_activado" if activo else "proveedor_desactivado",
              p.nombre)
        s.commit()
        return _proveedor_dict(p)

    @router.delete("/signals/providers/{pid}")
    @router.delete("/signals/proveedores/{pid}")
    def borrar_proveedor(pid: str, s=Depends(sesion)):
        p = s.get(SenalProveedor, pid)
        if p is None:
            raise HTTPException(404, "Proveedor no encontrado")
        if s.scalar(select(SenalTrading).where(
                SenalTrading.proveedor_id == pid)):
            raise HTTPException(409, "Tiene señales: desactívalo en vez de "
                                "borrarlo (se conserva el historial)")
        s.delete(p)
        _hist(s, "proveedor", pid, "proveedor_borrado", p.nombre)
        s.commit()
        return {"ok": True, "id": pid}

    # -- Destinos de distribución -----------------------------------------
    @router.get("/signals/destinations")
    @router.get("/signals/destinos")
    def listar_destinos(s=Depends(sesion)):
        return {"destinos": [_destino_dict(d) for d in s.scalars(
            select(SenalDestino).order_by(SenalDestino.nombre))]}

    @router.post("/signals/destinations", status_code=201)
    @router.post("/signals/destinos", status_code=201)
    def crear_destino(datos: DestinoIn, s=Depends(sesion)):
        did = _slug(datos.id, "dest")
        if s.get(SenalDestino, did):
            raise HTTPException(409, f"Destino ya existe: {did}")
        if s.scalar(select(SenalDestino).where(
                SenalDestino.nombre == datos.nombre.strip())):
            raise HTTPException(409, "Ya hay un destino con ese nombre")
        d = SenalDestino(id=did, nombre=datos.nombre.strip(), tipo=datos.tipo,
                         destino=_validar_destino(datos.tipo, datos.destino),
                         activo=datos.activo)
        _guardar_secreto_destino(d, datos.secreto)
        s.add(d)
        _hist(s, "destino", did, "destino_creado",
              f"{d.nombre} ({d.tipo}) secreto={'sí' if d.secreto_cifrado else 'no'}")
        s.commit()
        return _destino_dict(d)

    @router.get("/signals/destinations/{did}")
    @router.get("/signals/destinos/{did}")
    def ver_destino(did: str, s=Depends(sesion)):
        d = s.get(SenalDestino, did)
        if d is None:
            raise HTTPException(404, "Destino no encontrado")
        return _destino_dict(d)

    @router.put("/signals/destinations/{did}")
    @router.put("/signals/destinos/{did}")
    @router.patch("/signals/destinations/{did}")
    @router.patch("/signals/destinos/{did}")
    def actualizar_destino(did: str, datos: DestinoActualizarIn,
                           s=Depends(sesion)):
        d = s.get(SenalDestino, did)
        if d is None:
            raise HTTPException(404, "Destino no encontrado")
        tipo = datos.tipo or d.tipo
        destino = datos.destino if datos.destino is not None else d.destino
        d.destino = _validar_destino(tipo, destino)
        d.tipo = tipo
        if datos.nombre is not None:
            otro = s.scalar(select(SenalDestino).where(
                SenalDestino.nombre == datos.nombre.strip()))
            if otro and otro.id != did:
                raise HTTPException(409, "Ya hay un destino con ese nombre")
            d.nombre = datos.nombre.strip()
        if datos.borrar_secreto:
            d.secreto_cifrado = None
            d.secreto_ultimos4 = ""
        _guardar_secreto_destino(d, datos.secreto)
        if datos.activo is not None:
            d.activo = datos.activo
        _hist(s, "destino", did, "destino_actualizado",
              f"{d.nombre} ({d.tipo}) activo={d.activo}")
        s.commit()
        return _destino_dict(d)

    @router.post("/signals/destinations/{did}/activate")
    @router.post("/signals/destinations/{did}/activar")
    @router.post("/signals/destinos/{did}/activate")
    @router.post("/signals/destinos/{did}/activar")
    def activar_destino(did: str, s=Depends(sesion)):
        return _activar_destino(s, did, True)

    @router.post("/signals/destinations/{did}/deactivate")
    @router.post("/signals/destinations/{did}/desactivar")
    @router.post("/signals/destinos/{did}/deactivate")
    @router.post("/signals/destinos/{did}/desactivar")
    def desactivar_destino(did: str, s=Depends(sesion)):
        return _activar_destino(s, did, False)

    def _activar_destino(s, did: str, activo: bool):
        d = s.get(SenalDestino, did)
        if d is None:
            raise HTTPException(404, "Destino no encontrado")
        d.activo = activo
        _hist(s, "destino", did,
              "destino_activado" if activo else "destino_desactivado", d.nombre)
        s.commit()
        return _destino_dict(d)

    @router.delete("/signals/destinations/{did}")
    @router.delete("/signals/destinos/{did}")
    def borrar_destino(did: str, s=Depends(sesion)):
        d = s.get(SenalDestino, did)
        if d is None:
            raise HTTPException(404, "Destino no encontrado")
        s.delete(d)
        _hist(s, "destino", did, "destino_borrado", f"{d.nombre} ({d.tipo})")
        s.commit()
        return {"ok": True, "id": did}

    # -- Historial / auditoría de señales ----------------------------------
    @router.get("/signals/history")
    @router.get("/signals/historial")
    def historial(s=Depends(sesion), limite: int = Query(200, ge=1, le=1000),
                  senal_id: str | None = None, entidad: str | None = None):
        q = select(SenalHistorial).order_by(SenalHistorial.id.desc())
        if senal_id:
            q = q.where(SenalHistorial.senal_id == senal_id)
        if entidad:
            q = q.where(SenalHistorial.entidad == entidad)
        return {"historial": [_hist_dict(h) for h in s.scalars(q.limit(limite))]}

    @router.get("/signals/distributions")
    @router.get("/signals/envios")
    def envios(s=Depends(sesion), limite: int = Query(200, ge=1, le=1000),
               senal_id: str | None = None):
        q = select(SenalEnvio).order_by(SenalEnvio.creado_en.desc())
        if senal_id:
            q = q.where(SenalEnvio.senal_id == senal_id)
        return {"envios": [_envio_dict(e) for e in s.scalars(q.limit(limite))]}

    def _hist_dict(h: SenalHistorial) -> dict:
        return {"id": h.id, "senal_id": h.senal_id, "entidad": h.entidad,
                "entidad_id": h.entidad_id, "evento": h.evento,
                "detalle": h.detalle,
                "creado_en": _aware(h.creado_en).isoformat()
                             if h.creado_en else None}

    # -- Señales ------------------------------------------------------------
    @router.get("/signals")
    def listar_senales(s=Depends(sesion),
                       limite: int = Query(200, ge=1, le=1000),
                       estado: str | None = None,
                       proveedor_id: str | None = None,
                       simbolo: str | None = None):
        filas = list(s.scalars(select(SenalTrading).order_by(
            SenalTrading.creado_en.desc())))
        if any(_expirar(s, x) for x in filas):
            s.commit()
        if estado:
            filas = [x for x in filas if x.estado == estado]
        if proveedor_id:
            filas = [x for x in filas if x.proveedor_id == proveedor_id]
        if simbolo:
            filas = [x for x in filas if x.simbolo == simbolo.upper()]
        return {"senales": [_senal_dict(x) for x in filas[:limite]],
                "total": len(filas), "ejecucion_real": "BLOQUEADA"}

    @router.post("/signals/crear")
    @router.post("/signals/create")
    def crear_senal(datos: SenalCrearIn, s=Depends(sesion),
                    idempotency_key: str | None = Header(default=None)):
        clave = datos.clave_idempotencia or idempotency_key
        if not clave or len(clave) < 8 or len(clave) > 120:
            raise HTTPException(422, "clave_idempotencia requerida "
                                "(8-120) o cabecera Idempotency-Key")
        simbolo = datos.simbolo.strip().upper()
        if not re.fullmatch(r"[A-Z0-9]{2,15}([/-][A-Z0-9]{2,10})?", simbolo):
            raise HTTPException(422, "Símbolo no válido")
        numeros = [datos.entrada, datos.stop_loss, *datos.take_profits]
        if not all(math.isfinite(n) and n > 0 for n in numeros):
            raise HTTPException(422, "Entrada, stop y TP deben ser > 0 y finitos")
        if datos.mercado == "spot" and datos.direccion == "SHORT":
            raise HTTPException(422, "Spot no admite SHORT sin margen")
        if datos.apalancamiento > 1 and datos.mercado == "spot":
            raise HTTPException(422, "Spot no admite apalancamiento")
        exchange = _exchange(datos.exchange)
        if datos.mercado == "futuros" and not EXCHANGES[exchange]["futuros"]:
            raise HTTPException(422, "El exchange no declara futuros")
        if datos.mercado == "margen" and not EXCHANGES[exchange]["margen"]:
            raise HTTPException(422, "El exchange no declara margen")
        tps = datos.take_profits
        if datos.direccion == "LONG":
            if not datos.stop_loss < datos.entrada:
                raise HTTPException(422, "LONG: stop_loss debe ser < entrada")
            if any(tp <= datos.entrada for tp in tps):
                raise HTTPException(422, "LONG: cada TP debe ser > entrada")
            if tps != sorted(tps) or len(set(tps)) != len(tps):
                raise HTTPException(422, "LONG: TP en orden ascendente estricto")
        else:
            if not datos.stop_loss > datos.entrada:
                raise HTTPException(422, "SHORT: stop_loss debe ser > entrada")
            if any(tp >= datos.entrada for tp in tps):
                raise HTTPException(422, "SHORT: cada TP debe ser < entrada")
            if tps != sorted(tps, reverse=True) or len(set(tps)) != len(tps):
                raise HTTPException(422, "SHORT: TP en orden descendente estricto")
        ahora_ = ahora()
        if datos.vence_en is not None:
            vence = _aware(datos.vence_en)
        else:
            vence = ahora_ + timedelta(minutes=datos.vigencia_minutos or 60)
        if vence <= ahora_:
            raise HTTPException(422, "La señal ya estaría vencida: "
                                "vence_en debe ser futuro")
        if vence > ahora_ + timedelta(days=30):
            raise HTTPException(422, "Vencimiento máximo: 30 días")
        proveedor = s.get(SenalProveedor, datos.proveedor_id)
        if proveedor is None:
            raise HTTPException(404, "Proveedor no encontrado")
        if not proveedor.autorizado:
            raise HTTPException(403, "Proveedor no autorizado para enviar señales")
        if not proveedor.activo:
            raise HTTPException(403, "Proveedor desactivado")
        huella = hashlib.sha256(json.dumps({
            "proveedor_id": datos.proveedor_id, "simbolo": simbolo,
            "direccion": datos.direccion, "mercado": datos.mercado,
            "exchange": exchange, "entrada": datos.entrada,
            "stop_loss": datos.stop_loss, "take_profits": tps,
            "apalancamiento": datos.apalancamiento,
            "riesgo_pct": datos.riesgo_pct, "nota": datos.nota,
            "vence_en": _aware(datos.vence_en).isoformat() if datos.vence_en else None,
            "vigencia_minutos": datos.vigencia_minutos},
            sort_keys=True).encode()).hexdigest()
        existente = s.scalar(select(SenalTrading).where(
            SenalTrading.clave_idempotencia == clave))
        if existente:
            if existente.huella != huella:
                raise HTTPException(409, "clave_idempotencia ya usada con "
                                    "otra señal distinta")
            _expirar(s, existente)
            s.commit()
            return JSONResponse(status_code=200, content={
                **_senal_dict(existente), "duplicada_evitada": True,
                "idempotente": True})
        # Duplicada activa idéntica con otra clave: se rechaza, no se crea.
        for otra in s.scalars(select(SenalTrading).where(
                SenalTrading.proveedor_id == datos.proveedor_id,
                SenalTrading.simbolo == simbolo,
                SenalTrading.direccion == datos.direccion,
                SenalTrading.entrada == datos.entrada,
                SenalTrading.stop_loss == datos.stop_loss,
                SenalTrading.estado.in_(("pendiente", "aprobada")))):
            if _expirar(s, otra):
                continue
            if json.loads(otra.take_profits or "[]") == tps:
                s.commit()
                raise HTTPException(409, {
                    "mensaje": "Señal duplicada activa ya existente",
                    "duplicada": True, "senal_id": otra.id})
        x = SenalTrading(
            id="sig-" + uuid.uuid4().hex[:16], clave_idempotencia=clave,
            huella=huella, proveedor_id=datos.proveedor_id, simbolo=simbolo,
            direccion=datos.direccion, mercado=datos.mercado,
            exchange=exchange, entrada=datos.entrada,
            stop_loss=datos.stop_loss, take_profits=json.dumps(tps),
            apalancamiento=datos.apalancamiento, riesgo_pct=datos.riesgo_pct,
            nota=datos.nota, estado="pendiente", vence_en=vence)
        s.add(x)
        _hist(s, "senal", x.id, "creada",
              f"{simbolo} {datos.direccion} entrada={datos.entrada} "
              f"stop={datos.stop_loss} tp={tps} proveedor={proveedor.nombre}",
              senal_id=x.id)
        s.commit()
        return JSONResponse(status_code=201, content=_senal_dict(x))

    def _senal_o_404(s, senal_id: str) -> SenalTrading:
        x = s.get(SenalTrading, senal_id)
        if x is None:
            raise HTTPException(404, "Señal no encontrada")
        if _expirar(s, x):
            s.commit()
        return x

    @router.get("/signals/{senal_id}")
    def ver_senal(senal_id: str, s=Depends(sesion)):
        return _senal_dict(_senal_o_404(s, senal_id))

    @router.get("/signals/{senal_id}/history")
    @router.get("/signals/{senal_id}/historial")
    def historial_senal(senal_id: str, s=Depends(sesion)):
        _senal_o_404(s, senal_id)
        return {"historial": [_hist_dict(h) for h in s.scalars(
            select(SenalHistorial).where(
                SenalHistorial.senal_id == senal_id)
            .order_by(SenalHistorial.id))]}

    def _transicion(s, senal_id: str, datos: MotivoIn, desde: tuple,
                    hasta: str, evento: str):
        x = _senal_o_404(s, senal_id)
        if x.estado == "vencida":
            raise HTTPException(409, "Señal vencida: no ejecutable ni "
                                "aprobable; crea una nueva")
        if x.estado not in desde:
            raise HTTPException(409, f"No se puede pasar de {x.estado} a {hasta}")
        x.estado = hasta
        x.motivo_estado = datos.motivo
        _hist(s, "senal", x.id, evento,
              f"{x.simbolo} {x.direccion} -> {hasta}"
              + (f": {datos.motivo}" if datos.motivo else ""), senal_id=x.id)
        s.commit()
        return _senal_dict(x)

    @router.post("/signals/{senal_id}/approve")
    @router.post("/signals/{senal_id}/aprobar")
    def aprobar_senal(senal_id: str, datos: MotivoIn = Body(default_factory=MotivoIn),
                      s=Depends(sesion)):
        return _transicion(s, senal_id, datos, ("pendiente",),
                           "aprobada", "aprobada")

    @router.post("/signals/{senal_id}/reject")
    @router.post("/signals/{senal_id}/rechazar")
    def rechazar_senal(senal_id: str, datos: MotivoIn = Body(default_factory=MotivoIn),
                       s=Depends(sesion)):
        return _transicion(s, senal_id, datos, ("pendiente",),
                           "rechazada", "rechazada")

    @router.post("/signals/{senal_id}/cancel")
    @router.post("/signals/{senal_id}/cancelar")
    def cancelar_senal(senal_id: str, datos: MotivoIn = Body(default_factory=MotivoIn),
                       s=Depends(sesion)):
        return _transicion(s, senal_id, datos, ("pendiente", "aprobada"),
                           "cancelada", "cancelada")

    @router.post("/signals/{senal_id}/copy")
    @router.post("/signals/{senal_id}/copiar")
    def copiar_senal(senal_id: str, datos: CopiaIn = Body(default_factory=CopiaIn),
                     s=Depends(sesion)):
        x = _senal_o_404(s, senal_id)
        if x.estado == "vencida":
            raise HTTPException(409, "Señal vencida: no ejecutable")
        if x.estado != "aprobada":
            raise HTTPException(409, f"Solo se copia una señal aprobada "
                                f"(estado actual: {x.estado})")
        if datos.modo == "real":  # EJECUCION_REAL_PERMITIDA sigue en False
            motivo = ("Dinero real BLOQUEADO: copiar una señal nunca crea "
                      "una orden real; falta despliegue, validación sin "
                      "retiro, autorización expresa y pruebas críticas")
            _hist(s, "copia", x.id, "copia_real_bloqueada",
                  f"{x.simbolo} {x.direccion}: {motivo}", senal_id=x.id)
            s.commit()
            return JSONResponse(status_code=403, content={
                "estado": "bloqueada", "orden_creada": False,
                "ejecucion_real": "BLOQUEADA", "motivo": motivo,
                "senal_id": x.id})
        exchange = _exchange(datos.exchange or x.exchange)
        clave_orden = (f"senal-{x.id}-{datos.clave_idempotencia}"
                       if datos.clave_idempotencia
                       else f"senal-{x.id}-{uuid.uuid4().hex[:12]}")[:120]
        existente = s.scalar(select(TradingOrden).where(
            TradingOrden.client_order_id == clave_orden))
        if existente:
            return {"estado": existente.estado, "orden": _orden(existente),
                    "duplicada_evitada": True, "paper": True,
                    "ejecucion_real": "BLOQUEADA"}
        tps = json.loads(x.take_profits or "[]")
        orden_in = OrdenIn(
            client_order_id=clave_orden, exchange=exchange,
            mercado=x.mercado, simbolo=x.simbolo,
            lado="long" if x.direccion == "LONG" else "short",
            tipo="limit", precio=x.entrada, monto_usd=datos.monto_usd,
            stop_loss=x.stop_loss, take_profit=tps[0] if tps else None,
            apalancamiento=x.apalancamiento, paper=True)
        riesgo = _config(s, "riesgo", {"capital_total": 10000,
            "riesgo_operacion_pct": 1, "exposicion_max_pct": 50,
            "max_simultaneas": 5, "limite_apalancamiento": 3})
        abiertas = list(s.scalars(select(TradingPosicion).where(
            TradingPosicion.abierta.is_(True))))
        kill = bool(_config(s, "kill", {"activo": False}).get("activo"))
        motivos = evaluar_riesgo(riesgo, orden_in, len(abiertas),
                                 sum(p.monto_usd for p in abiertas), kill)
        orden = TradingOrden(
            id=uuid.uuid4().hex[:20], client_order_id=clave_orden,
            exchange=exchange, mercado=x.mercado, simbolo=x.simbolo,
            lado=orden_in.lado, tipo="limit", precio=x.entrada,
            monto_usd=datos.monto_usd, paper=True,
            estado="rechazada" if motivos else "pendiente",
            motivo=("; ".join(motivos) if motivos else
                    f"Solicitud paper por copia de señal {x.id}; pendiente "
                    f"de precio de entrada, no es orden real"))
        s.add(orden)
        _hist(s, "copia", x.id,
              "copia_paper_rechazada" if motivos else "copia_paper",
              f"{x.simbolo} {x.direccion} orden_paper={orden.id} "
              f"estado={orden.estado} monto_usd={datos.monto_usd}",
              senal_id=x.id)
        s.commit()
        return {"estado": orden.estado, "orden": _orden(orden),
                "paper": True, "ejecucion_real": "BLOQUEADA",
                "senal_id": x.id}

    @router.post("/signals/{senal_id}/distribute")
    @router.post("/signals/{senal_id}/distribuir")
    @router.post("/signals/{senal_id}/enviar")
    def distribuir_senal(senal_id: str, datos: DistribuirIn = Body(default_factory=DistribuirIn),
                         s=Depends(sesion)):
        x = _senal_o_404(s, senal_id)
        if x.estado == "vencida":
            raise HTTPException(409, "Señal vencida: no se distribuye")
        if x.estado != "aprobada":
            raise HTTPException(409, f"Solo se distribuye una señal aprobada "
                                f"(estado actual: {x.estado})")
        if datos.destino_ids:
            destinos = []
            for did in datos.destino_ids:
                d = s.get(SenalDestino, did)
                if d is None:
                    raise HTTPException(404, f"Destino no encontrado: {did}")
                if not d.activo:
                    raise HTTPException(409, f"Destino desactivado: {d.nombre}")
                destinos.append(d)
        else:
            destinos = list(s.scalars(select(SenalDestino).where(
                SenalDestino.activo.is_(True))))
        envios = []
        for d in destinos:
            previo = s.scalar(select(SenalEnvio).where(
                SenalEnvio.senal_id == x.id, SenalEnvio.destino_id == d.id))
            if previo:
                envios.append({**_envio_dict(previo),
                               "duplicada_evitada": True})
                continue
            # Sin conector real telegram/webhook/api: NO se envía ni se
            # simula; el intento queda registrado como no_enviado.
            envio = SenalEnvio(
                id="env-" + uuid.uuid4().hex[:16], senal_id=x.id,
                destino_id=d.id, destino_nombre=d.nombre, tipo=d.tipo,
                estado="no_enviado",
                motivo=f"Sin conector real de {d.tipo} configurado en el "
                       f"backend: no se envió ni se simuló el envío")
            s.add(envio)
            _hist(s, "envio", envio.id, "distribucion_no_enviada",
                  f"{x.simbolo} {x.direccion} -> {d.nombre} ({d.tipo}): "
                  f"no_enviado, sin conector real", senal_id=x.id)
            envios.append(_envio_dict(envio))
        s.commit()
        return {"senal_id": x.id, "envios": envios,
                "enviados": 0, "no_enviados": len(envios),
                "nota": "Ningún envío se simuló: sin conector real quedan "
                        "no_enviado"}

    @router.get("/signals/{senal_id}/distributions")
    @router.get("/signals/{senal_id}/envios")
    def envios_senal(senal_id: str, s=Depends(sesion)):
        _senal_o_404(s, senal_id)
        return {"envios": [_envio_dict(e) for e in s.scalars(
            select(SenalEnvio).where(SenalEnvio.senal_id == senal_id)
            .order_by(SenalEnvio.creado_en))]}
