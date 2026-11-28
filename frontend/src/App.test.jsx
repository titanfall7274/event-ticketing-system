import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import App from './App'

describe('App', () => {
  it('서비스 제목을 렌더링한다', () => {
    // when
    render(<App />)

    // then
    expect(screen.getByRole('heading', { name: 'Ticketing' })).toBeInTheDocument()
  })
})
