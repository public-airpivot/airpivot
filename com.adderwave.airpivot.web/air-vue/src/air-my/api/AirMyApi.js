async function request(url, options = {}) {
  const response = await fetch(url, {
    credentials: 'include',
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {})
    },
    ...options
  })

  const contentType = response.headers.get('content-type') || ''

  if (!response.ok) {
    let message = '요청 처리 중 오류가 발생했습니다.'

    try {
      if (contentType.includes('application/json')) {
        const data = await response.json()
        message = data.message || data.error || data.result || message
      } else {
        const text = await response.text()
        message = text || message
      }
    } catch (e) {
      console.error('AirMyApi error parsing failed response:', e)
    }

    throw new Error(message)
  }

  if (contentType.includes('application/json')) {
    return await response.json()
  }

  return await response.text()
}

export const airMyApi = {
  getMyBookings() {
    return request('/user/air-bookings/my')
  },

  getMyBookingDetail(bookingCode) {
    return request(`/user/air-bookings/my/${encodeURIComponent(bookingCode)}`)
  },

  cancelMyBooking(bookingCode) {
    return request(`/user/air-bookings/my/${encodeURIComponent(bookingCode)}/cancel`, {
      method: 'POST'
    })
  }
}