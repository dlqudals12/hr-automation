import React from 'react'

export default function PageHeader({ section = '사용자 관리', title, description, action }) {
  return <><div className="breadcrumb">{section} / {title}</div>
    <div className="heading"><div><h1>{title}</h1><p>{description}</p></div>{action}</div></>
}
