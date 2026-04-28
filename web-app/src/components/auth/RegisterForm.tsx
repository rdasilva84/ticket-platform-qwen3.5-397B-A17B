'use client'

import { useState } from 'react'
import { useRouter } from 'next/navigation'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Alert } from '@/components/ui/alert'
import { Spinner } from '@/components/ui/spinner'
import { useAuth } from '@/context/AuthContext'

export function RegisterForm() {
const [username, setUsername] = useState('')
const [email, setEmail] = useState('')
const [password, setPassword] = useState('')
const [confirmPassword, setConfirmPassword] = useState('')
const [error, setError] = useState('')
const [loading, setLoading] = useState(false)
const { register } = useAuth()
const router = useRouter()

const handleSubmit = async (e: React.FormEvent) => {
e.preventDefault()
setError('')

if (password !== confirmPassword) {
setError('As senhas não coincidem')
return
}

if (password.length < 6) {
setError('A senha deve ter pelo menos 6 caracteres')
return
}

if (!email.includes('@')) {
setError('Digite um email válido')
return
}

setLoading(true)

try {
await register(username, password, email)
router.push('/events')
} catch {
setError('Erro ao cadastrar usuário')
} finally {
setLoading(false)
}
}

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
<div>
<label className="block text-sm font-medium text-gray-700 mb-1">
Usuário
</label>
<Input
type="text"
value={username}
onChange={(e) => setUsername(e.target.value)}
placeholder="Escolha um usuário"
required
/>
</div>

<div>
<label className="block text-sm font-medium text-gray-700 mb-1">
Email
</label>
<Input
type="email"
value={email}
onChange={(e) => setEmail(e.target.value)}
placeholder="seu@email.com"
required
/>
</div>

<div>
<label className="block text-sm font-medium text-gray-700 mb-1">
Senha
</label>
<Input
type="password"
value={password}
onChange={(e) => setPassword(e.target.value)}
placeholder="Crie uma senha"
required
/>
</div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">
          Confirmar Senha
        </label>
        <Input
          type="password"
          value={confirmPassword}
          onChange={(e) => setConfirmPassword(e.target.value)}
          placeholder="Confirme sua senha"
          required
        />
      </div>

      {error && <Alert variant="destructive">{error}</Alert>}

      <Button type="submit" className="w-full" disabled={loading}>
        {loading ? <Spinner /> : 'Cadastrar'}
      </Button>
    </form>
  )
}
