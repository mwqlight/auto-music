<template>
  <div class="music-app">
    <header class="app-header">
      <h1 class="app-title">Auto Music</h1>
      <div class="header-actions">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索音乐..."
          style="width: 300px; margin-right: 10px"
          @keyup.enter="searchMusic"
        >
          <template #append>
            <el-button @click="searchMusic" icon="Search" />
          </template>
        </el-input>
        <el-button type="primary" @click="showUploadDialog = true" icon="Upload">
          上传音乐
        </el-button>
      </div>
    </header>

    <main class="app-main">
      <div class="music-list-container">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="全部音乐" name="all">
            <MusicList :musics="musicList" @play="playMusic" @toggle-favorite="toggleFavorite" @delete="deleteMusic" />
          </el-tab-pane>
          <el-tab-pane label="收藏音乐" name="favorite">
            <MusicList :musics="favoriteList" @play="playMusic" @toggle-favorite="toggleFavorite" @delete="deleteMusic" />
          </el-tab-pane>
          <el-tab-pane label="网络音乐" name="network">
            <div class="network-search-container">
              <el-input
                v-model="networkSearchKeyword"
                placeholder="搜索网络音乐..."
                style="width: 300px; margin-bottom: 20px"
                @keyup.enter="searchNetworkMusic"
              >
                <template #append>
                  <el-button @click="searchNetworkMusic" icon="Search" />
                </template>
              </el-input>
              <MusicList :musics="networkMusicList" @play="playMusic" @toggle-favorite="toggleFavorite" @delete="deleteMusic" />
            </div>
          </el-tab-pane>
          <el-tab-pane label="AI生成音乐" name="ai">
            <div class="ai-generate-container">
              <el-form :model="aiGenerateForm" label-width="100px" style="margin-bottom: 20px">
                <el-form-item label="音乐描述">
                  <el-input v-model="aiGenerateForm.prompt" placeholder="请输入音乐描述，例如：欢快的钢琴曲" />
                </el-form-item>
                <el-form-item label="音乐时长">
                  <el-input-number v-model="aiGenerateForm.duration" :min="10" :max="300" :step="10" placeholder="时长（秒）" />
                </el-form-item>
                <el-form-item label="音乐风格">
                  <el-select v-model="aiGenerateForm.style" placeholder="请选择音乐风格">
                    <el-option label="流行" value="pop" />
                    <el-option label="摇滚" value="rock" />
                    <el-option label="古典" value="classical" />
                    <el-option label="爵士" value="jazz" />
                    <el-option label="电子" value="electronic" />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="generateAIMusic" :loading="aiGenerating">生成音乐</el-button>
                </el-form-item>
              </el-form>
              <MusicList :musics="aiMusicList" @play="playMusic" @toggle-favorite="toggleFavorite" @delete="deleteMusic" />
            </div>
          </el-tab-pane>
          <el-tab-pane label="视频转音乐" name="video-to-music">
            <div class="video-to-music-container">
              <el-form :model="videoToMusicForm" label-width="100px" style="margin-bottom: 20px">
                <el-form-item label="视频URL">
                  <el-input v-model="videoToMusicForm.url" placeholder="请输入视频URL，例如：https://www.youtube.com/watch?v=dQw4w9WgXcQ" />
                </el-form-item>
                <el-form-item label="音乐格式">
                  <el-select v-model="videoToMusicForm.format" placeholder="请选择音乐格式">
                    <el-option label="MP3" value="mp3" />
                    <el-option label="WAV" value="wav" />
                    <el-option label="FLAC" value="flac" />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="convertVideoToMusic" :loading="videoConverting">提取音乐</el-button>
                </el-form-item>
              </el-form>
              <MusicList :musics="convertedMusicList" @play="playMusic" @toggle-favorite="toggleFavorite" @delete="deleteMusic" />
            </div>
          </el-tab-pane>
          <el-tab-pane label="播放列表" name="playlist">
            <div class="playlist-container">
              <div class="playlist-header">
                <el-input
                  v-model="newPlaylistName"
                  placeholder="新建播放列表名称"
                  style="width: 250px; margin-right: 10px"
                />
                <el-button type="primary" @click="createPlaylist" :disabled="!newPlaylistName.trim()">新建播放列表</el-button>
              </div>
              <div class="playlist-list">
                <el-card v-for="playlist in playlists" :key="playlist.id" class="playlist-card">
                  <div class="playlist-info">
                    <h3>{{ playlist.name }}</h3>
                    <p>{{ playlist.musics.length }}首音乐</p>
                  </div>
                  <div class="playlist-actions">
                    <el-button @click="playPlaylist(playlist)" icon="PlayArrow" size="small">播放</el-button>
                    <el-button @click="deletePlaylist(playlist.id)" icon="Delete" size="small">删除</el-button>
                  </div>
                </el-card>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <div class="player-container">
        <div v-if="currentMusic" class="player">
          <div class="player-info">
            <div class="music-cover">
              <el-icon size="64" color="#fff"><Music /></el-icon>
            </div>
            <div class="music-details">
              <h3>{{ currentMusic.title }}</h3>
              <p>{{ currentMusic.artist }} - {{ currentMusic.album }}</p>
            </div>
          </div>

          <div class="lyric-container">
            <div class="lyric-content">
              <p v-if="currentLyric" class="current-lyric">{{ currentLyric }}</p>
              <p v-else class="no-lyric">暂无歌词</p>
            </div>
          </div>

          <div class="player-controls">
            <el-slider
              v-model="currentTime"
              :max="duration"
              @change="seek"
              style="width: 100%; margin-bottom: 10px"
            />
            <div class="control-buttons">
              <el-button @click="playPrevious" icon="SkipPrevious" size="small">上一首</el-button>
              <el-button
                :type="isPlaying ? 'primary' : 'default'"
                @click="togglePlay"
                :icon="isPlaying ? 'Pause' : 'PlayArrow'"
                size="large"
              >
                {{ isPlaying ? '暂停' : '播放' }}
              </el-button>
              <el-button @click="stopMusic" icon="Stop" size="small">停止</el-button>
              <el-button @click="playNext" icon="SkipNext" size="small">下一首</el-button>
              <el-button @click="showVolumeDialog = true" icon="VolumeUp" size="small">音量</el-button>
            </div>
          </div>
        </div>
        <div v-else class="player-placeholder">
          <el-icon size="48" color="#999"><Music /></el-icon>
          <p>请选择一首音乐播放</p>
        </div>
      </div>
    </main>

    <!-- 上传对话框 -->
    <el-dialog v-model="showUploadDialog" title="上传音乐" width="500px">
      <el-upload
        class="upload-demo"
        action="/api/music/upload"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        :file-list="uploadFileList"
        accept=".mp3,.wav,.flac"
        :auto-upload="false"
        ref="uploadRef"
      >
        <template #trigger>
          <el-button type="primary">选择音乐文件</el-button>
        </template>
        <el-button style="margin-left: 10px" type="success" @click="submitUpload">
          上传到服务器
        </el-button>
        <template #tip>
          <div class="el-upload__tip">只能上传 mp3/wav/flac 文件，且不超过 100MB</div>
        </template>
      </el-upload>
    </el-dialog>

    <!-- 音量调节对话框 -->
    <el-dialog v-model="showVolumeDialog" title="音量调节" width="300px">
      <el-slider v-model="volume" :max="100" @change="adjustVolume" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import MusicList from '../components/MusicList.vue'

const searchKeyword = ref('')
const activeTab = ref('all')
const showUploadDialog = ref(false)
const showVolumeDialog = ref(false)
const uploadFileList = ref([])
const uploadRef = ref(null)

const musicList = ref([])
const favoriteList = ref([])
const networkMusicList = ref([])
const aiMusicList = ref([])
const currentMusic = ref(null)
const currentIndex = ref(-1)
const isPlaying = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const volume = ref(80)

const networkSearchKeyword = ref('')
const aiGenerateForm = reactive({
  prompt: '',
  duration: 60,
  style: 'pop'
})
const aiGenerating = ref(false)

const videoToMusicForm = reactive({
  url: '',
  format: 'mp3'
})
const videoConverting = ref(false)
const convertedMusicList = ref([])

const currentLyric = ref('')

const newPlaylistName = ref('')
const playlists = ref([
  { id: 1, name: '我的播放列表', musics: [] },
  { id: 2, name: '喜欢的音乐', musics: [] }
])

const audio = new Audio()

// 初始化获取音乐列表
const fetchMusicList = async () => {
  try {
    const response = await axios.get('/api/music')
    musicList.value = response.data
    updateFavoriteList()
  } catch (error) {
    ElMessage.error('获取音乐列表失败')
  }
}

// 搜索音乐
const searchMusic = async () => {
  if (!searchKeyword.value.trim()) {
    fetchMusicList()
    return
  }
  try {
    const response = await axios.get(`/api/music/search?keyword=${encodeURIComponent(searchKeyword.value)}`)
    musicList.value = response.data
  } catch (error) {
    ElMessage.error('搜索失败')
  }
}

// 搜索网络音乐
const searchNetworkMusic = async () => {
  if (!networkSearchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  try {
    const response = await axios.get(`/api/music/search/network?keyword=${encodeURIComponent(networkSearchKeyword.value)}`)
    networkMusicList.value = response.data
  } catch (error) {
    ElMessage.error('网络音乐搜索失败')
  }
}

// 生成AI音乐
const generateAIMusic = async () => {
  if (!aiGenerateForm.prompt.trim()) {
    ElMessage.warning('请输入音乐描述')
    return
  }
  
  aiGenerating.value = true
  try {
    const response = await axios.post('/api/music/generate/ai', aiGenerateForm)
    if (response.data.status === 'success') {
      const aiMusic = response.data.music
      aiMusicList.value.push(aiMusic)
      ElMessage.success('AI音乐生成成功')
    } else {
      ElMessage.error('AI音乐生成失败')
    }
  } catch (error) {
    ElMessage.error('AI音乐生成失败')
  } finally {
    aiGenerating.value = false
  }
}

// 视频转音乐
const convertVideoToMusic = async () => {
  if (!videoToMusicForm.url.trim()) {
    ElMessage.warning('请输入视频URL')
    return
  }
  
  videoConverting.value = true
  try {
    const response = await axios.post('/api/music/convert/video', videoToMusicForm)
    if (response.data.status === 'success') {
      const convertedMusic = response.data.music
      convertedMusicList.value.push(convertedMusic)
      ElMessage.success('音乐提取成功')
    } else {
      ElMessage.error('音乐提取失败')
    }
  } catch (error) {
    ElMessage.error('音乐提取失败')
  } finally {
    videoConverting.value = false
  }
}

// 更新收藏列表
const updateFavoriteList = () => {
  favoriteList.value = musicList.value.filter(music => music.isFavorite)
}

// 播放音乐
const playMusic = (music, index) => {
  currentMusic.value = music
  currentIndex.value = index
  audio.src = music.filePath
  audio.play()
  isPlaying.value = true
}

// 切换播放/暂停
const togglePlay = () => {
  if (isPlaying.value) {
    audio.pause()
  } else {
    audio.play()
  }
  isPlaying.value = !isPlaying.value
}

// 播放上一首
const playPrevious = () => {
  if (currentIndex.value > 0) {
    playMusic(musicList.value[currentIndex.value - 1], currentIndex.value - 1)
  } else {
    ElMessage.info('已经是第一首了')
  }
}

// 播放下一首
const playNext = () => {
  if (currentIndex.value < musicList.value.length - 1) {
    playMusic(musicList.value[currentIndex.value + 1], currentIndex.value + 1)
  } else {
    ElMessage.info('已经是最后一首了')
  }
}

// 停止音乐
const stopMusic = () => {
  audio.pause()
  audio.currentTime = 0
  isPlaying.value = false
  currentTime.value = 0
}

// 调整进度
const seek = (time) => {
  audio.currentTime = time
}

// 调整音量
const adjustVolume = (vol) => {
  audio.volume = vol / 100
}

// 切换收藏状态
const toggleFavorite = async (id) => {
  try {
    await axios.put(`/api/music/favorite/${id}`)
    fetchMusicList()
    ElMessage.success('收藏状态更新成功')
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

// 删除音乐
const deleteMusic = async (id) => {
  try {
    await axios.delete(`/api/music/${id}`)
    fetchMusicList()
    ElMessage.success('删除成功')
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

// 上传成功处理
const handleUploadSuccess = () => {
  ElMessage.success('上传成功')
  showUploadDialog.value = false
  uploadFileList.value = []
  fetchMusicList()
}

// 上传失败处理
const handleUploadError = () => {
  ElMessage.error('上传失败')
}

// 提交上传
const submitUpload = () => {
  uploadRef.value.submit()
}

// 音频事件监听
const setupAudioEvents = () => {
  audio.addEventListener('timeupdate', () => {
    currentTime.value = audio.currentTime
    // 这里可以添加歌词同步逻辑
    // 例如：根据当前播放时间查找对应的歌词
  })

  audio.addEventListener('loadedmetadata', () => {
    duration.value = audio.duration
  })

  audio.addEventListener('ended', () => {
    isPlaying.value = false
    playNext()
  })

  audio.addEventListener('error', () => {
    ElMessage.error('播放失败')
    isPlaying.value = false
  })
}

// 创建播放列表
const createPlaylist = () => {
  if (!newPlaylistName.value.trim()) return
  
  const newPlaylist = {
    id: Date.now(),
    name: newPlaylistName.value.trim(),
    musics: []
  }
  
  playlists.value.push(newPlaylist)
  newPlaylistName.value = ''
  ElMessage.success('播放列表创建成功')
}

// 播放播放列表
const playPlaylist = (playlist) => {
  if (playlist.musics.length === 0) {
    ElMessage.warning('播放列表为空')
    return
  }
  
  // 这里可以添加播放列表的逻辑
  // 例如：将播放列表设置为当前播放列表，并播放第一首音乐
  ElMessage.info(`开始播放播放列表：${playlist.name}`)
}

// 删除播放列表
const deletePlaylist = (id) => {
  const index = playlists.value.findIndex(playlist => playlist.id === id)
  if (index !== -1) {
    playlists.value.splice(index, 1)
    ElMessage.success('播放列表删除成功')
  }
}

onMounted(() => {
  fetchMusicList()
  setupAudioEvents()
  audio.volume = volume.value / 100
})
</script>

<style scoped>
.music-app {
  width: 100%;
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.app-header {
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: rgba(0, 0, 0, 0.2);
  backdrop-filter: blur(10px);
}

.app-title {
  font-size: 28px;
  font-weight: bold;
  margin: 0;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
}

.header-actions {
  display: flex;
  align-items: center;
}

.app-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.music-list-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.player-container {
  background: rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(10px);
  padding: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.player {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.player-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.music-cover {
  width: 64px;
  height: 64px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.music-details h3 {
  margin: 0 0 5px 0;
  font-size: 18px;
}

.music-details p {
  margin: 0;
  font-size: 14px;
  opacity: 0.8;
}

.player-controls {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.control-buttons {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
}

.player-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  color: #999;
}

/* 滚动条样式 */
.music-list-container::-webkit-scrollbar {
  width: 8px;
}

.music-list-container::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
}

.music-list-container::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.3);
  border-radius: 4px;
}

.music-list-container::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.5);
}
</style>
