import React from 'react'

export default function PageHeader({ section = 'HR 운영', title, description, action }) {
  return <><div className="breadcrumb">{section} / {title}</div>
    <div className="heading"><div><h1>{title}</h1><p>{description}</p></div>{action}</div></>
}
