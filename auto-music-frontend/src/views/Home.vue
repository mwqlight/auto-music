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

          <div class="player-controls">
            <el-slider
              v-model="currentTime"
              :max="duration"
              @change="seek"
              style="width: 100%; margin-bottom: 10px"
            />
            <div class="control-buttons">
              <el-button @click="playPrevious" icon="SkipPrevious" circle />
              <el-button
                :type="isPlaying ? 'primary' : 'default'"
                @click="togglePlay"
                :icon="isPlaying ? 'Pause' : 'PlayArrow'"
                circle
                size="large"
              />
              <el-button @click="playNext" icon="SkipNext" circle />
              <el-button @click="showVolumeDialog = true" icon="VolumeUp" circle />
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
const currentMusic = ref(null)
const currentIndex = ref(-1)
const isPlaying = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const volume = ref(80)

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
