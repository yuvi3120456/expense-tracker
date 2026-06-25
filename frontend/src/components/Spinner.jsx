export default function Spinner({ center = false }) {
  if (center) {
    return (
      <div className="spinner-center">
        <div className="spinner" role="status" aria-label="Loading" />
      </div>
    )
  }
  return <div className="spinner" role="status" aria-label="Loading" />
}
