export function canShowLookupWorkspace({ selectedBooking, result, guestResults }) {
  return !selectedBooking && !result && !guestResults
}

export function shouldShowPrimaryLookup(state) {
  return !state.isLoggedIn && canShowLookupWorkspace(state)
}

export function shouldShowGuestLookupPanel(state) {
  return shouldShowPrimaryLookup(state) && !!state.showGuestLookup
}

export function getGuestLookupToggleLabel(showGuestLookup) {
  return showGuestLookup ? '예약번호 찾기 닫기' : '예약번호를 모르시나요?'
}

export function getGuestLookupScrollTop(panelTop, scrollY, offset = 96) {
  return Math.max(0, panelTop + scrollY - offset)
}
