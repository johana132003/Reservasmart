import { useEffect, useRef } from 'react'
import { Link, Navigate, NavLink, Route, Routes, useLocation } from 'react-router'
import { CalendarCheck, CalendarSearch, Clock3, DoorOpen, LayoutDashboard, Menu, X } from 'lucide-react'
import Dashboard from './pages/Dashboard'
import Salas from './pages/Salas'
import Disponibilidad from './pages/Disponibilidad'
import Reservas from './pages/Reservas'

const rutas = [
  { ruta: '/', titulo: 'Dashboard', icono: LayoutDashboard, vista: Dashboard },
  { ruta: '/salas', titulo: 'Salas', icono: DoorOpen, vista: Salas },
  { ruta: '/disponibilidad', titulo: 'Disponibilidad', icono: CalendarSearch, vista: Disponibilidad },
  { ruta: '/reservas', titulo: 'Reservas', icono: CalendarCheck, vista: Reservas },
]

function Marca({ cerrar }) {
  return (
    <Link className="marca" to="/" onClick={cerrar}>
      <img src="/marca.svg" alt="" width="38" height="38" />
      <span>Reserva<span>Smart</span></span>
    </Link>
  )
}

function Navegacion({ cerrar }) {
  return (
    <div className="lateral">
      <div className="cabecera-lateral">
        <Marca cerrar={cerrar} />
        {cerrar && <button className="boton-menu" aria-label="Cerrar menú" onClick={cerrar}><X /></button>}
      </div>
      <nav aria-label="Menú principal">
        <p className="titulo-menu">Menú principal</p>
        {rutas.map(({ ruta, titulo, icono: Icono }) => (
          <NavLink key={ruta} to={ruta} end onClick={cerrar}>
            <Icono size={21} aria-hidden="true" />{titulo}
          </NavLink>
        ))}
      </nav>
      <div className="horario">
        <Clock3 size={21} aria-hidden="true" />
        <div><strong>08:00 – 18:00</strong><span>Hora de Bogotá</span></div>
      </div>
    </div>
  )
}

export default function App() {
  const menu = useRef(null)
  const { pathname } = useLocation()

  useEffect(() => {
    document.title = (rutas.find(item => item.ruta === pathname)?.titulo ?? 'Inicio') + ' · ReservaSmart'
    menu.current.close()
    window.scrollTo(0, 0)
  }, [pathname])

  return (
    <>
      <aside className="lateral-escritorio"><Navegacion /></aside>
      <header className="barra-movil">
        <Marca />
        <button className="boton-menu" aria-label="Abrir menú" onClick={() => menu.current.showModal()}>
          <Menu />
        </button>
      </header>
      <dialog ref={menu} aria-label="Navegación" className="menu-movil"
        onClick={e => { if (e.target === menu.current) menu.current.close() }}>
        <Navegacion cerrar={() => menu.current.close()} />
      </dialog>
      <main>
        <div className="contenido">
          <Routes>
            {rutas.map(({ ruta, vista: Vista }) => <Route key={ruta} path={ruta} element={<Vista />} />)}
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </div>
      </main>
    </>
  )
}
