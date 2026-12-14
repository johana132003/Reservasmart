import { useEffect, useId, useRef } from 'react'
import { CheckCircle2, CircleAlert, DoorOpen, Inbox, X } from 'lucide-react'

export function Cabecera({ titulo, descripcion, children }) {
  return (
    <header className="cabecera-pagina">
      <div>
        <h1>{titulo}</h1>
        {descripcion && <p>{descripcion}</p>}
      </div>
      {children}
    </header>
  )
}

export function Modal({ titulo, cerrar, ocupado, children }) {
  const referencia = useRef(null)
  const tituloId = useId()
  useEffect(() => {
    const modal = referencia.current
    modal.showModal()
    return () => modal.close()
  }, [])
  return (
    <dialog className="ventana" ref={referencia} aria-labelledby={tituloId}
      onCancel={e => { e.preventDefault(); if (!ocupado) cerrar() }}>
      <header>
        <h2 id={tituloId}>{titulo}</h2>
        <button type="button" className="boton-icono" aria-label="Cerrar" disabled={ocupado} onClick={cerrar}>
          <X size={21} />
        </button>
      </header>
      <div className="cuerpo-modal">{children}</div>
    </dialog>
  )
}

export function Aviso({ tipo = 'error', cerrar, children }) {
  const referencia = useRef(null)
  useEffect(() => {
    referencia.current.scrollIntoView({ block: 'nearest' })
  }, [])
  const exito = tipo === 'exito'
  const Icono = exito ? CheckCircle2 : CircleAlert
  return (
    <div ref={referencia} role={exito ? 'status' : 'alert'} className={'aviso ' + tipo}>
      <Icono size={20} aria-hidden="true" />
      <div>{children}</div>
      {cerrar && <button type="button" className="boton-icono" aria-label="Cerrar mensaje" onClick={cerrar}>
        <X size={18} />
      </button>}
    </div>
  )
}

export function Cargando() {
  return (
    <div className="cargando" role="status">
      <span className="spinner-border spinner-border-sm" aria-hidden="true" /> Cargando…
    </div>
  )
}

export function Vacio({ mensaje }) {
  return <div className="vacio" role="status"><Inbox aria-hidden="true" size={30} />{mensaje}</div>
}

export function NombreSala({ sala }) {
  return (
    <span className="nombre-sala">
      <span className="icono-sala"><DoorOpen size={19} aria-hidden="true" /></span>
      <span>{sala.nombre}</span>
    </span>
  )
}

export function Estado({ activo, reserva }) {
  const positivo = reserva ? reserva === 'CONFIRMADA' : activo
  const etiqueta = reserva ? (positivo ? 'Confirmada' : 'Cancelada') : (positivo ? 'Activa' : 'Inactiva')
  return <span className={'estado ' + (positivo ? 'positivo' : reserva ? 'cancelada' : 'inactivo')}>{etiqueta}</span>
}
