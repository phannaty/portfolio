import client from './client'

// Each function maps to one Spring Boot endpoint.
// Laravel equivalent: calling your own API routes or using repositories.

export const getProfile    = ()       => client.get('/profile')
export const getExperiences = ()      => client.get('/experiences')
export const getProjects   = ()       => client.get('/projects')
export const getSkills     = ()       => client.get('/skills')
export const sendContact   = (data)   => client.post('/contact', data)
export const login         = (data)   => client.post('/auth/login', data)

// Admin — protected (JWT required)
export const createExperience = (data)     => client.post('/experiences', data)
export const updateExperience = (id, data) => client.put(`/experiences/${id}`, data)
export const deleteExperience = (id)       => client.delete(`/experiences/${id}`)

export const createProject = (data)     => client.post('/projects', data)
export const updateProject = (id, data) => client.put(`/projects/${id}`, data)
export const deleteProject = (id)       => client.delete(`/projects/${id}`)
