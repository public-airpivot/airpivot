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
        message = data.message || data.error || message
      } else {
        const text = await response.text()
        message = text || message
      }
    } catch (e) {
		console.error('AirLookupApi error parsing failed response:', e)
	}

    throw new Error(message)
  }

  if (contentType.includes('application/json')) {
    return await response.json()
  }

  return await response.text()
}

export const airLookupApi = {
  lookupBooking(bookingCode, phone) {
    const query = new URLSearchParams({
      bookingCode,
      phone
    }).toString()

    return request(`/user/air-bookings/lookup?${query}`)
  },

  findBookings(name, phone, email) {
    const query = new URLSearchParams({
      name,
      phone,
      email
    }).toString()

    return request(`/user/air-bookings/find?${query}`)
  },

  guestCancel(bookingCode, phone) {
    return request('/user/air-bookings/guest-cancel', {
      method: 'POST',
      body: JSON.stringify({
        bookingCode,
        phone
      })
    })
  }
}