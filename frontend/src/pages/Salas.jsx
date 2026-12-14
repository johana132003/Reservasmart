import { useEffect, useState } from 'react'
import { Eye, Pencil, Plus, Power } from 'lucide-react'
import { api } from '../api/client'
import { Cabecera, Modal, Aviso, Cargando, Vacio, NombreSala, Estado } from '../components/ui'

const titulos = {
  crear: 'Nueva sala',
  ver: 'Detalle de la sala',
  editar: 'Editar sala',
  desactivar: 'Desactivar sala',
}

function capacidadTexto(capacidad) {
  return capacidad === 1 ? '1 persona' : `${capacidad} personas`
}

function DialogoSala({ accion, id, cerrar, alGuardar }) {
  const [sala, setSala] = useState(null)
  const [ocupado, setOcupado] = useState(false)
  const [error, setError] = useState('')
  const [campos, setCampos] = useState({})

  useEffect(() => {
    if (!id) return
    const controlador = new AbortController()
    api.sala(id, controlador.signal)
      .then(setSala)
      .catch((fallo) => {
        if (!controlador.signal.aborted) setError(fallo.message)
      })
    return () => controlador.abort()
  }, [id])

  async function guardar(evento) {
    evento.preventDefault()
    if (ocupado) return
    const formulario = new FormData(evento.currentTarget)
    const nombre = formulario.get('nombre').trim()
    const capacidad = Number(formulario.get('capacidad'))
    const errores = {}
    if (!nombre) errores.nombre = 'Escribe un nombre para la sala.'
    if (!Number.isInteger(capacidad) || capacidad < 1) {
      errores.capacidad = 'La capacidad debe ser un número entero mayor que cero.'
    } else if (capacidad > 2147483647) {
      errores.capacidad = 'La capacidad supera el valor máximo permitido.'
    }
    setError('')
    setCampos(errores)
    if (Object.keys(errores).length) return

    const datos = { nombre, capacidad }
    if (accion === 'crear') {
      await enviar(() => api.crearSala(datos), 'Sala creada correctamente.')
    } else {
      await enviar(() => api.editarSala(id, datos), 'Cambios guardados.')
    }
  }

  async function enviar(operacion, mensaje) {
    setOcupado(true)
    try {
      await operacion()
      alGuardar(mensaje)
    } catch (fallo) {
      setError(fallo.message)
      setCampos(fallo.campos || {})
    } finally {
      setOcupado(false)
    }
  }

  return (
    <Modal titulo={titulos[accion]} cerrar={cerrar} ocupado={ocupado}>
      {error && <Aviso tipo="error">{error}</Aviso>}
      {id && !sala && !error && <Cargando />}

      {sala && accion === 'ver' && (
        <>
          <dl className="detalle">
            <div><dt>Nombre</dt><dd>{sala.nombre}</dd></div>
            <div><dt>Capacidad</dt><dd>{capacidadTexto(sala.capacidad)}</dd></div>
            <div><dt>Estado</dt><dd><Estado activo={sala.activa} /></dd></div>
          </dl>
          <div className="acciones-modal">
            <button className="btn btn-light" onClick={cerrar}>Cerrar</button>
          </div>
        </>
      )}

      {sala && accion === 'desactivar' && (
        <>
          <p>¿Quieres desactivar <strong>{sala.nombre}</strong>? La sala dejará de admitir reservas y conservará su historial.</p>
          <div className="acciones-modal">
            <button className="btn btn-light" disabled={ocupado} onClick={cerrar}>Cancelar</button>
            <button className="btn btn-danger" disabled={ocupado}
              onClick={() => enviar(() => api.desactivarSala(id), 'Sala desactivada.')}>
              {ocupado ? 'Desactivando…' : 'Desactivar sala'}
            </button>
          </div>
        </>
      )}

      {(accion === 'crear' || (accion === 'editar' && sala)) && (
        <form onSubmit={guardar} noValidate>
          <div className="mb-3">
            <label className="form-label" htmlFor="sala-nombre">Nombre de la sala</label>
            <input id="sala-nombre" name="nombre" required defaultValue={sala?.nombre}
              className={`form-control${campos.nombre ? ' is-invalid' : ''}`}
              disabled={ocupado} aria-invalid={!!campos.nombre}
              aria-describedby={campos.nombre ? 'error-nombre' : undefined} />
            {campos.nombre && <div id="error-nombre" role="alert" className="invalid-feedback">{campos.nombre}</div>}
          </div>
          <label className="form-label" htmlFor="sala-capacidad">Capacidad (personas)</label>
          <input id="sala-capacidad" name="capacidad" required defaultValue={sala?.capacidad}
            type="number" inputMode="numeric" min="1" step="1" max="2147483647"
            className={`form-control${campos.capacidad ? ' is-invalid' : ''}`}
            disabled={ocupado} aria-invalid={!!campos.capacidad}
            aria-describedby={campos.capacidad ? 'error-capacidad' : undefined} />
          {campos.capacidad && <div id="error-capacidad" role="alert" className="invalid-feedback">{campos.capacidad}</div>}
          <div className="acciones-modal">
            <button type="button" className="btn btn-light" disabled={ocupado} onClick={cerrar}>Cancelar</button>
            <button type="submit" className="btn btn-primary" disabled={ocupado}>
              {ocupado ? 'Guardando…' : accion === 'crear' ? 'Crear sala' : 'Guardar cambios'}
            </button>
          </div>
        </form>
      )}
    </Modal>
  )
}

export default function Salas() {
  const [salas, setSalas] = useState(null)
  const [dialogo, setDialogo] = useState(null)
  const [mensaje, setMensaje] = useState('')
  const [error, setError] = useState('')
  const [revision, setRevision] = useState(0)

  useEffect(() => {
    const controlador = new AbortController()
    api.salas(controlador.signal)
      .then(setSalas)
      .catch((fallo) => {
        if (!controlador.signal.aborted) setError(fallo.message)
      })
    return () => controlador.abort()
  }, [revision])

  function recargar(aviso = '') {
    setDialogo(null)
    setMensaje(aviso)
    setError('')
    setSalas(null)
    setRevision((actual) => actual + 1)
  }

  return (
    <>
      <Cabecera titulo="Salas" descripcion="Administra las salas de estudio y los espacios de trabajo.">
        <button className="btn btn-primary" onClick={() => setDialogo({ accion: 'crear' })}>
          <Plus size={19} aria-hidden="true" /> Nueva sala
        </button>
      </Cabecera>
      {mensaje && <Aviso tipo="exito" cerrar={() => setMensaje('')}>{mensaje}</Aviso>}
      {error && <Aviso tipo="error">{error} <button className="btn btn-light btn-sm" onClick={() => recargar()}>Reintentar</button></Aviso>}
      <section className="panel" aria-labelledby="titulo-salas">
        <div className="titulo-panel"><h2 id="titulo-salas">Listado de salas</h2></div>
        {!salas && !error && <Cargando />}
        {salas?.length === 0 && <Vacio mensaje="Aún no hay salas. Usa Nueva sala para crear la primera." />}
        {salas?.length > 0 && (
          <table className="table tabla-datos" aria-labelledby="titulo-salas">
            <thead>
              <tr>
                <th scope="col">Sala</th><th scope="col">Capacidad</th><th scope="col">Estado</th>
                <th scope="col" className="text-end">Acciones</th>
              </tr>
            </thead>
            <tbody>
              {salas.map((sala) => (
                <tr key={sala.id}>
                  <td><NombreSala sala={sala} /></td>
                  <td data-label="Capacidad">{capacidadTexto(sala.capacidad)}</td>
                  <td data-label="Estado"><Estado activo={sala.activa} /></td>
                  <td className="acciones-fila" data-label="Acciones">
                    <button className="boton-icono" title="Ver detalle" aria-label={`Ver detalle de ${sala.nombre}`}
                      onClick={() => setDialogo({ accion: 'ver', id: sala.id })}><Eye size={18} /></button>
                    <button className="boton-icono" title="Editar sala" aria-label={`Editar ${sala.nombre}`}
                      onClick={() => setDialogo({ accion: 'editar', id: sala.id })}><Pencil size={17} /></button>
                    <button className="boton-icono peligro" title={sala.activa ? 'Desactivar sala' : 'Sala inactiva'}
                      aria-label={`Desactivar ${sala.nombre}`} disabled={!sala.activa}
                      onClick={() => setDialogo({ accion: 'desactivar', id: sala.id })}><Power size={18} /></button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
      {dialogo && <DialogoSala {...dialogo} cerrar={() => setDialogo(null)} alGuardar={recargar} />}
    </>
  )
}
