import axios from 'axios'

// 上传音频文件到MinIO
export const uploadAudio = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return axios.post('/api/audio/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 删除MinIO中的音频文件
export const deleteAudio = (fileName) => {
  return axios.delete(`/api/audio/${fileName}`)
}

// 获取音频文件的签名URL
export const getAudioUrl = (fileName) => {
  return axios.get(`/api/audio/${fileName}`)
}