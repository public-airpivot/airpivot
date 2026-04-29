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
      console.error('PackageLookupApi error parsing failed response:', e)
    }

    throw new Error(message)
  }

  if (contentType.includes('application/json')) {
    return await response.json()
  }

  return await response.text()
}

export const packageLookupApi = {
  lookupBooking(reservationCode, phone) {
    const query = new URLSearchParams({
      reservationCode,
      phone
    }).toString()

    return request(`/user/package-bookings/lookup?${query}`)
  },

  findBookings(name, phone, email) {
    const query = new URLSearchParams({
      name,
      phone,
      email
    }).toString()

    return request(`/user/package-bookings/find?${query}`)
  },

  guestCancel(reservationCode, phone) {
    return request('/user/package-bookings/guest-cancel', {
      method: 'POST',
      body: JSON.stringify({
        reservationCode,
        phone
      })
    })
  }
}