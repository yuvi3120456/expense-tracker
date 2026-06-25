const currencyFormatter = new Intl.NumberFormat('en-US', {
  style: 'currency',
  currency: 'USD',
  minimumFractionDigits: 2,
})

export function formatCurrency(value) {
  const num = typeof value === 'number' ? value : parseFloat(value)
  if (Number.isNaN(num)) return currencyFormatter.format(0)
  return currencyFormatter.format(num)
}

export function formatDate(isoDateString) {
  if (!isoDateString) return ''
  const [year, month, day] = isoDateString.split('-')
  const date = new Date(Number(year), Number(month) - 1, Number(day))
  return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' })
}

export function todayIso() {
  const d = new Date()
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}
