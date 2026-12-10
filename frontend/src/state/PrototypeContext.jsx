import React, { createContext, useContext, useEffect, useState } from 'react'
import { prototypeInitialState } from '../interfaces/prototype.js'
import { loadPrototype, savePrototype, resetPrototype, prototypeStorageKey } from '../api/prototype.js'

const PrototypeContext = createContext(null)
export function PrototypeProvider({ children }) {
  const [data, setData] = useState(loadPrototype)

  useEffect(() => { savePrototype(data) }, [data])
  useEffect(() => {
    const sync = event => {
      if (event.key !== prototypeStorageKey || !event.newValue) return
      try { setData(JSON.parse(event.newValue)) } catch { /* 잘못된 미리보기 저장값은 무시한다. */ }
    }
    window.addEventListener('storage', sync)
    return () => window.removeEventListener('storage', sync)
  }, [])

  function reset() {
    resetPrototype()
    setData(prototypeInitialState)
  }

  return <PrototypeContext.Provider value={{ data, setData, reset }}>{children}</PrototypeContext.Provider>
}

export function usePrototype() { return useContext(PrototypeContext) }
