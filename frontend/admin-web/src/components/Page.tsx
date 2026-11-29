import type { ReactNode } from 'react'

export function Page({
  title,
  action,
  children,
}: {
  title: string
  action?: ReactNode
  children: ReactNode
}) {
  return (
    <div className="mx-auto min-w-0 max-w-[1600px] space-y-5 p-4 lg:p-8">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="font-serif text-3xl font-bold">{title}</h1>
        {action}
      </div>
      {children}
    </div>
  )
}