import { test, expect } from '@playwright/test'
import { abrirModulo, fechaFutura, nombreUnico } from './helpers'

async function crearSala(page, testInfo, prefijo) {
  await abrirModulo(page, 'Salas')
  const nombre = nombreUnico(prefijo, testInfo.project.name)
  await page.getByRole('button', { name: 'Nueva sala' }).click()
  const dialogo = page.getByRole('dialog', { name: 'Nueva sala' })
  await dialogo.getByLabel('Nombre de la sala').fill(nombre)
  await dialogo.getByLabel('Capacidad (personas)').fill('6')
  await dialogo.getByRole('button', { name: 'Crear sala', exact: true }).click()
  await expect(page.getByRole('status').filter({ hasText: 'Sala creada correctamente.' })).toBeVisible()
  return nombre
}

async function consultarDisponibilidad(page, nombre, fecha, inicio = '') {
  await abrirModulo(page, 'Disponibilidad')
  await page.getByLabel('Sala').selectOption({ label: nombre })
  await page.getByLabel('Fecha').fill(fecha)
  await page.getByLabel('Franja horaria').selectOption(inicio)
  await page.getByRole('button', { name: 'Consultar', exact: true }).click()
  await expect(page.getByRole('heading', { name: nombre, exact: true })).toBeVisible()
}

test('consulta disponibilidad y registra una reserva con confirmación', async ({ page, request }, testInfo) => {
  await page.goto('/')
  const nombre = await crearSala(page, testInfo, 'Sala Reserva')
  const fecha = fechaFutura(3)
  await consultarDisponibilidad(page, nombre, fecha, '09:00')

  const franja = page.getByRole('button', { name: /09:00 – 10:00/ })
  await expect(franja).toBeEnabled()
  await franja.click()
  await page.getByRole('dialog', { name: 'Confirmar reserva' })
    .getByRole('button', { name: 'Confirmar reserva', exact: true }).click()

  await expect(page.getByRole('status').filter({ hasText: 'Reserva confirmada.' })).toBeVisible()
  await expect(page.getByRole('button', { name: /09:00 – 10:00/ })).toBeDisabled()

  const salaOption = await page.locator('#sala option').filter({ hasText: nombre }).getAttribute('value')
  const duplicada = await request.post('/api/reservas', {
    data: { salaId: Number(salaOption), fecha, inicio: '09:00' },
  })
  expect(duplicada.status()).toBe(409)
  expect(await duplicada.json()).toMatchObject({ codigo: 'FRANJA_OCUPADA' })
})

test('cancelar una reserva libera su franja para una reserva nueva', async ({ page }, testInfo) => {
  await page.goto('/')
  const nombre = await crearSala(page, testInfo, 'Sala Cancelacion')
  const fecha = fechaFutura(4)

  await consultarDisponibilidad(page, nombre, fecha, '12:00')
  await page.getByRole('button', { name: /12:00 – 13:00/ }).click()
  await page.getByRole('dialog', { name: 'Confirmar reserva' })
    .getByRole('button', { name: 'Confirmar reserva', exact: true }).click()
  await expect(page.getByRole('status').filter({ hasText: 'Reserva confirmada.' })).toBeVisible()

  await abrirModulo(page, 'Reservas')
  const fila = page.getByRole('row').filter({ hasText: nombre }).filter({ hasText: 'Confirmada' })
  await expect(fila).toBeVisible()
  await fila.getByRole('button', { name: /Cancelar reserva/ }).click()
  await page.getByRole('dialog', { name: 'Cancelar reserva' })
    .getByRole('button', { name: 'Sí, cancelar reserva', exact: true }).click()

  await expect(page.getByRole('status').filter({ hasText: 'Reserva cancelada.' })).toBeVisible()
  await consultarDisponibilidad(page, nombre, fecha, '12:00')
  await expect(page.getByRole('button', { name: /12:00 – 13:00/ })).toBeEnabled()

  await page.getByRole('button', { name: /12:00 – 13:00/ }).click()
  await page.getByRole('dialog', { name: 'Confirmar reserva' })
    .getByRole('button', { name: 'Confirmar reserva', exact: true }).click()
  await expect(page.getByRole('status').filter({ hasText: 'Reserva confirmada.' })).toBeVisible()
})
