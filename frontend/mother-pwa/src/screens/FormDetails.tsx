import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { Page } from '../components/Page'
import { getMyForm } from '../api/forms'
import type { AssignedForm, FormAnswers} from '../types'

export default function FormDetails() {
  const { assignmentId = '' } = useParams() //gets the ID of the form from the URL

  //states for the assigned form, loading state, and error state
  const [assigned, setAssigned] = useState<AssignedForm>()
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  // answer saving state
  const [answers, setAnswers] = useState<FormAnswers>({})
  function updateAnswer(questionId: string, value: string) {
    setAnswers({ ...answers, [questionId]: value })
  }

  // style for all the input fields
  const inputClass = 'min-h-11 rounded-xl border border-[var(--border)] bg-white p-3'

  // load the assigned form
  useEffect(() => {
    getMyForm(assignmentId)
      .then((data) => setAssigned(data))
      .catch(() => setError('Could not load this form.'))
      .finally(() => setLoading(false))
  }, [assignmentId])

  // handle loading, error, and not found states
  if (loading) {
    return <Page title="Form"><p className="text-[var(--muted)]">Loading…</p></Page>
  }
  if (error) {
    return <Page title="Form" back="/forms"><p className="text-[var(--alert)]">{error}</p></Page>
  }
  if (!assigned) {
    return <Page title="Form not found" back="/forms"><p>This form isn't available.</p></Page>
  }

  // get form details from the assigned form
  const form = assigned.form

  return (
    <Page title={form.title} back="/forms">
      <p>{form.description}</p>
      <p className="text-[13px] text-[var(--muted)]">Due {assigned.dueDate}</p>

      {/* Questions */}
      <ol className="flex flex-col gap-3">
        {form.questions.map((question) => (
            <li key={question.id} className="flex flex-col gap-2 rounded-2xl border border-[var(--border)] bg-white p-4">
            <p id={`${question.id}-label`} className="font-medium text-[var(--ink)]">
              {question.label} {question.required ? '(required)' : '(optional)'}
            </p>

            {/* Short Answers*/}
            {question.type === 'shortText' && (
              <input
                aria-labelledby={`${question.id}-label`}
                value={answers[question.id] ?? ''}
                onChange={(e) => updateAnswer(question.id, e.target.value)}
                className={inputClass}
              />
            )}

            {/* Long answers */}
            {question.type === 'longText' && (
              <textarea
                aria-labelledby={`${question.id}-label`}
                rows={4}
                value={answers[question.id] ?? ''}
                onChange={(e) => updateAnswer(question.id, e.target.value)}
                className={inputClass}
              />
            )}

            {/* Yes/No question*/}
            {question.type === 'yesNo' && (
              <div role="radiogroup" aria-labelledby={`${question.id}-label`} className="flex gap-6">
                <label className="flex min-h-11 items-center gap-2">
                  <input
                    type="radio"
                    name={question.id}
                    checked={answers[question.id] === 'Yes'}
                    onChange={() => updateAnswer(question.id, 'Yes')}
                  />
                  Yes
                </label>
                <label className="flex min-h-11 items-center gap-2">
                  <input
                    type="radio"
                    name={question.id}
                    checked={answers[question.id] === 'No'}
                    onChange={() => updateAnswer(question.id, 'No')}
                  />
                  No
                </label>
              </div>
            )}

            {/* Multiple choice*/}
            {question.type === 'multipleChoice' && (
              <div role="radiogroup" aria-labelledby={`${question.id}-label`} className="flex flex-col">
                {question.options?.map((option) => (
                  <label key={option} className="flex min-h-11 items-center gap-2">
                    <input
                      type="radio"
                      name={question.id}
                      checked={answers[question.id] === option}
                      onChange={() => updateAnswer(question.id, option)}
                    />
                    {option}
                  </label>
                ))}
              </div>
            )}

          </li>
        ))}
      </ol>
    </Page>
  )
}