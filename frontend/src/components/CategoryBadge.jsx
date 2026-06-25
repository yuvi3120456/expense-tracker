import { categoryMeta } from '../utils/constants'

export default function CategoryBadge({ category }) {
  const meta = categoryMeta(category)
  return (
    <span
      className="cat-badge"
      style={{ background: `color-mix(in srgb, ${meta.color} 16%, white)`, color: meta.color }}
    >
      <span className="cat-dot" style={{ background: meta.color }} />
      {meta.label}
    </span>
  )
}
