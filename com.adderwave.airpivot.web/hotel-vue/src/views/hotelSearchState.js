function pickString(query, key) {
  const value = query?.[key]
  if (Array.isArray(value)) return value[0] ?? ''
  return value == null ? '' : String(value)
}

function pickBoolean(query, key) {
  const value = pickString(query, key).toLowerCase()
  return value === 'true' || value === '1' || value === 'yes'
}

export function parseStarChecks(starRating) {
  return String(starRating || '')
    .split(',')
    .map(value => Number(value.trim()))
    .filter(value => Number.isInteger(value) && value > 0)
}

export function parseRouteState(query) {
  const starRating = pickString(query, 'starRating')
  const segment = pickString(query, 'segment')

  return {
    sort: pickString(query, 'sort') || 'ranking',
    filters: {
      starRating,
      priceRange: pickString(query, 'priceRange'),
      hasBreakfast: pickBoolean(query, 'hasBreakfast'),
      accommodationTag: pickString(query, 'accommodationTag'),
      segment
    },
    starChecks: parseStarChecks(starRating)
  }
}

export function buildRouteQuery(query, filters, sort) {
  const next = {}
  const keysToKeep = ['countryCode', 'destinationCode', 'checkIn', 'checkOut', 'adults', 'children']

  keysToKeep.forEach(key => {
    const value = pickString(query, key)
    if (value) next[key] = value
  })

  if (filters.starRating) next.starRating = filters.starRating
  if (filters.priceRange) next.priceRange = filters.priceRange
  if (filters.hasBreakfast) next.hasBreakfast = 'true'
  if (filters.accommodationTag) next.accommodationTag = filters.accommodationTag
  if (filters.segment) next.segment = filters.segment
  if (sort && sort !== 'ranking') next.sort = sort

  return next
}
