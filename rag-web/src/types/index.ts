export interface UserVO {
  id: number
  username: string
  email: string
}

export interface KnowledgeBaseVO {
  id: number
  name: string
  description: string | null
  collectionId: string
  ownerId: number | null
  createdAt: string
}

export interface DocumentVO {
  id: number
  filename: string
  fileType: string
  fileSize: number
  vectorIds: string
  kbId: number
  status: 'pending' | 'indexing' | 'completed' | 'error'
  sourceUrl: string | null
  createdAt: string
}

export interface ConversationVO {
  id: number
  title: string
  createdAt: string
}

export interface MessageVO {
  id: number
  conversationId: number
  question: string
  answer: string
  retrieverResources: RetrieverResource[]
  createdAt: string
}

export interface RetrieverResource {
  position: number
  dataset_name: string
  document_name: string
  content: string
  score: number
}

export interface DifySseEvent {
  event: 'message' | 'message_end' | 'agent_message' | 'agent_thought' | 'agent_message_end'
  id?: string
  answer?: string
  conversation_id?: string
  message_id?: string
  retriever_resources?: RetrieverResource[]
}

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  password: string
  email: string
}

export interface KbCreateRequest {
  name: string
  description?: string
}

export interface ChatRequest {
  question: string
  conversationId?: string
  kbIds?: number[]
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}
