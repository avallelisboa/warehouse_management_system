import { useForm, Controller } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Button, MenuItem, Stack, TextField } from '@mui/material'
import { useFeedback } from '../hooks/useFeedback.js'
import { Feedback } from './Feedback.jsx'

/** Small shared form for flat resource records; workflow line forms stay in their modules. */
export function RecordForm({ fields, initial = {}, onSubmit, submitLabel = 'Save', resetOnSuccess = true }) {
  const schema = z.object(Object.fromEntries(fields.map((field) => [field.name,
    field.schema || (field.required === false ? z.string() : z.string().trim().min(1, `${field.label} is required`)),
  ])))
  const defaults = Object.fromEntries(fields.map((field) => [field.name, String(initial[field.name] ?? field.defaultValue ?? '')]))
  const { control, handleSubmit, reset } = useForm({ defaultValues: defaults, resolver: zodResolver(schema) })
  const feedback = useFeedback()
  return <Stack component="form" spacing={2} onSubmit={handleSubmit(async (values) => {
    const result = await feedback.run(() => onSubmit(values))
    if (result && resetOnSuccess) reset(defaults)
  })}>
    <Feedback {...feedback} />
    {fields.map((field) => <Controller key={field.name} name={field.name} control={control}
      render={({ field: input, fieldState }) => <TextField {...input} label={field.label}
        type={field.type || 'text'} select={Boolean(field.options)} error={Boolean(fieldState.error)}
        helperText={fieldState.error?.message || field.help} size="small"
        autoComplete={field.type === 'password' ? 'new-password' : 'off'}>
        {field.options?.map((option) => <MenuItem key={option.value} value={String(option.value)}>{option.label}</MenuItem>)}
      </TextField>} />)}
    <Button variant="contained" type="submit" disabled={feedback.busy}>{submitLabel}</Button>
  </Stack>
}
