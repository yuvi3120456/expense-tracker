// Mirrors the fixed Category enum on the backend (com.expensetracker.entity.Category).
// Keeping color + label metadata here means every component (badges, bars, forms)
// stays visually consistent without duplicating this mapping.
export const CATEGORIES = [
  { value: 'FOOD', label: 'Food', color: 'var(--cat-food)' },
  { value: 'TRAVEL', label: 'Travel', color: 'var(--cat-travel)' },
  { value: 'BILLS', label: 'Bills', color: 'var(--cat-bills)' },
  { value: 'SHOPPING', label: 'Shopping', color: 'var(--cat-shopping)' },
  { value: 'ENTERTAINMENT', label: 'Entertainment', color: 'var(--cat-entertainment)' },
  { value: 'HEALTH', label: 'Health', color: 'var(--cat-health)' },
  { value: 'EDUCATION', label: 'Education', color: 'var(--cat-education)' },
  { value: 'OTHERS', label: 'Others', color: 'var(--cat-others)' },
]

export function categoryMeta(value) {
  return CATEGORIES.find((c) => c.value === value) || CATEGORIES[CATEGORIES.length - 1]
}
