import React from 'react'

const paths = {
  dashboard: <><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/></>,
  inbox: <><path d="M4 4h16v16H4z"/><path d="M4 14h5l2 3h2l2-3h5"/></>,
  user: <><circle cx="12" cy="8" r="4"/><path d="M4 21c1-4 4-6 8-6s7 2 8 6"/></>,
  users: <><circle cx="9" cy="8" r="3"/><path d="M2 20c0-4 3-6 7-6s7 2 7 6"/><path d="M17 5a3 3 0 0 1 0 6m2 4c2 1 3 3 3 5"/></>,
  chat: <path d="M4 4h16v13H8l-4 4V4z"/>,
  history: <><circle cx="12" cy="12" r="9"/><path d="M12 7v5l4 2"/></>,
  building: <><path d="M4 21V4h16v17M2 21h20"/><path d="M8 8h2m4 0h2M8 12h2m4 0h2M9 21v-5h6v5"/></>,
  folder: <path d="M3 6h7l2 2h9v12H3V6z"/>,
  settings: <><circle cx="12" cy="12" r="3"/><path d="M12 2v3m0 14v3M2 12h3m14 0h3M5 5l2 2m10 10 2 2M19 5l-2 2M7 17l-2 2"/></>,
  key: <><circle cx="8" cy="15" r="4"/><path d="M11 12 21 2l1 4-3 1-1 3-3 1"/></>,
  sliders: <><path d="M4 6h16M4 12h16M4 18h16"/><circle cx="9" cy="6" r="2"/><circle cx="16" cy="12" r="2"/><circle cx="11" cy="18" r="2"/></>,
  file: <><path d="M5 2h10l4 4v16H5z"/><path d="M15 2v5h4M8 12h8m-8 4h8"/></>,
  terminal: <><rect x="2" y="3" width="20" height="18" rx="2"/><path d="m6 8 4 4-4 4m6 0h6"/></>,
  shield: <path d="M12 2 21 6v6c0 5-4 8-9 10-5-2-9-5-9-10V6l9-4z"/>,
  activity: <path d="M2 12h4l3-7 5 14 3-7h5"/>,
  chart: <><path d="M3 21h18M6 17V9m6 8V3m6 14v-6"/></>,
  git: <><circle cx="6" cy="4" r="2"/><circle cx="6" cy="20" r="2"/><circle cx="18" cy="8" r="2"/><path d="M6 6v12m0-8c0-2 2-2 5-2h5"/></>,
  link: <><path d="M9 15 15 9M8 8l2-2a5 5 0 0 1 7 7l-2 2m-6-6-2 2a5 5 0 0 0 7 7l2-2"/></>,
  chevron: <path d="m9 6 6 6-6 6"/>,
  bell: <><path d="M5 17h14l-2-3V9a5 5 0 0 0-10 0v5zM10 20h4"/></>,
  menu: <path d="M3 6h18M3 12h18M3 18h18"/>,
  search: <><circle cx="10" cy="10" r="7"/><path d="m15 15 6 6"/></>,
  plus: <path d="M12 3v18M3 12h18"/>,
  refresh: <><path d="M20 11a8 8 0 0 0-14-5L3 9m0-5v5h5M4 13a8 8 0 0 0 14 5l3-3m0 5v-5h-5"/></>
}

export default function Icon({ name, size = 16 }) {
  return <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor"
    strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{paths[name] || paths.file}</svg>
}
