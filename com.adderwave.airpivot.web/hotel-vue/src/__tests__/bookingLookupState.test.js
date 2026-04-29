import { describe, expect, it } from 'vitest'
import {
  canShowLookupWorkspace,
  getGuestLookupScrollTop,
  getGuestLookupToggleLabel,
  shouldShowGuestLookupPanel,
  shouldShowPrimaryLookup
} from '../views/bookingLookupState'

describe('bookingLookupState', () => {
  it('shows the primary lookup form only for signed-out users in the base state', () => {
    expect(
      shouldShowPrimaryLookup({
        isLoggedIn: false,
        selectedBooking: null,
        result: null,
        guestResults: null
      })
    ).toBe(true)

    expect(
      shouldShowPrimaryLookup({
        isLoggedIn: true,
        selectedBooking: null,
        result: null,
        guestResults: null
      })
    ).toBe(false)
  })

  it('opens the guest lookup panel only when the helper is toggled on in the base state', () => {
    expect(
      shouldShowGuestLookupPanel({
        isLoggedIn: false,
        showGuestLookup: true,
        selectedBooking: null,
        result: null,
        guestResults: null
      })
    ).toBe(true)

    expect(
      shouldShowGuestLookupPanel({
        isLoggedIn: false,
        showGuestLookup: true,
        selectedBooking: null,
        result: { bookingNo: 'HTL-00000001' },
        guestResults: null
      })
    ).toBe(false)
  })

  it('treats guest search results as leaving the base lookup workspace', () => {
    expect(
      canShowLookupWorkspace({
        selectedBooking: null,
        result: null,
        guestResults: ['HTL-00000001']
      })
    ).toBe(false)
  })

  it('updates the toggle label based on the panel state', () => {
    expect(getGuestLookupToggleLabel(false)).toBe('예약번호를 모르시나요?')
    expect(getGuestLookupToggleLabel(true)).toBe('예약번호 찾기 닫기')
  })

  it('calculates a clamped scroll target for the guest lookup panel', () => {
    expect(getGuestLookupScrollTop(320, 800, 120)).toBe(1000)
    expect(getGuestLookupScrollTop(40, 0, 120)).toBe(0)
  })
})
