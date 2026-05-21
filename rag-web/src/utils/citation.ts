export function stripThinking(text: string): string {
  return text.replace(/<think>[\s\S]*?<\/think>/g, '')
}

export function highlightCitations(html: string): string {
  return html.replace(/\[(\d+)\]/g, (_, num) =>
    `<sup class="citation-badge" data-citation="${num}">[${num}]</sup>`
  )
}
