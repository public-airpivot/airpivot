import { describe, expect, it } from 'vitest'
import { buildRouteQuery, parseRouteState, parseStarChecks } from '../views/hotelSearchState'

describe('hotelSearchState', () => {
  it('parses route query into filter state', () => {
    const state = parseRouteState({
      starRating: '5,4',
      priceRange: '100000~200000',
      hasBreakfast: 'true',
      accommodationTag: '호텔',
      segment: 'Most popular,Hotels with spa',
      sort: 'priceLow'
    })

    expect(state.sort).toBe('priceLow')
    expect(state.filters).toEqual({
      starRating: '5,4',
      priceRange: '100000~200000',
      hasBreakfast: true,
      accommodationTag: '호텔',
      segment: 'Most popular,Hotels with spa'
    })
    expect(state.starChecks).toEqual([5, 4])
  })

  it('builds a compact route query from active filters', () => {
    const query = buildRouteQuery(
      {
        countryCode: 'KR',
        destinationCode: 'ICN',
        adults: '2',
        children: '0',
        unused: 'ignore-me'
      },
      {
        starRating: '4,5',
        priceRange: '',
        hasBreakfast: true,
        accommodationTag: '',
        segment: 'Most popular'
      },
      'priceHigh'
    )

    expect(query).toEqual({
      countryCode: 'KR',
      destinationCode: 'ICN',
      adults: '2',
      children: '0',
      starRating: '4,5',
      hasBreakfast: 'true',
      segment: 'Most popular',
      sort: 'priceHigh'
    })
  })

  it('keeps only valid star values', () => {
    expect(parseStarChecks('5, 4, 3, nope, 0, -1')).toEqual([5, 4, 3])
  })
})
