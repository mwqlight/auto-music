<template>
  <div class="music-list">
    <el-table
      :data="musics"
      style="width: 100%"
      :show-header="false"
      class="music-table"
    >
      <el-table-column width="60">
        <template #default="{ $index }">
          <el-button
            @click="$emit('play', scope.row, $index)"
            :icon="scope.row.id === currentPlayingId ? 'Pause' : 'PlayArrow'"
            circle
            size="small"
          />
        </template>
      </el-table-column>
      <el-table-column>
        <template #default="{ row }">
          <div class="music-info">
            <h4>{{ row.title }}</h4>
            <p>{{ row.artist }} - {{ row.album }}</p>
          </div>
        </template>
      </el-table-column>
      <el-table-column width="100">
        <template #default="{ row }">
          <el-button
            @click="$emit('toggle-favorite', row.id)"
            :icon="row.isFavorite ? 'StarFilled' : 'Star'"
            :type="row.isFavorite ? 'warning' : 'default'"
            circle
            size="small"
          />
        </template>
      </el-table-column>
      <el-table-column width="80">
        <template #default="{ row }">
          <el-button
            @click="$emit('delete', row.id)"
            icon="Delete"
            type="danger"
            circle
            size="small"
          />
        </template>
      </el-table-column>
    </el-table>
    <div v-if="musics.length === 0" class="empty-state">
      <el-icon size="48" color="#999"><Music /></el-icon>
      <p>暂无音乐</p>
    </div>
  </div>
</template>

<script setup>
import { ref, defineProps, defineEmits } from 'vue'

const props = defineProps({
  musics: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['play', 'toggle-favorite', 'delete'])

const currentPlayingId = ref(null)
</script>

<style scoped>
.music-list {
  width: 100%;
  height: 100%;
}

.music-table {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border-radius: 8px;
  overflow: hidden;
}

.music-table ::v-deep .el-table__body {
  background: transparent;
}

.music-table ::v-deep .el-table__row {
  background: rgba(255, 255, 255, 0.05);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  color: #fff;
}

.music-table ::v-deep .el-table__row:hover {
  background: rgba(255, 255, 255, 0.1);
}

.music-info h4 {
  margin: 0 0 5px 0;
  font-size: 16px;
  font-weight: 500;
}

.music-info p {
  margin: 0;
  font-size: 14px;
  opacity: 0.8;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  color: #999;
}
</style>
