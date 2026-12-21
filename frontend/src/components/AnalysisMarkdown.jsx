import Markdown from 'react-markdown'
import remarkGfm from 'remark-gfm'

const components = {
  table: ({ node: _node, ...props }) => (
    <div className="prototype-table-wrap" role="region" aria-label="Markdown 표" tabIndex={0}>
      <table {...props} />
    </div>
  )
}

export default function AnalysisMarkdown({ text }) {
  return (
    <div className="analysis-markdown">
      <Markdown remarkPlugins={[remarkGfm]} components={components} skipHtml disallowedElements={['img']}>
        {text}
      </Markdown>
    </div>
  )
}
