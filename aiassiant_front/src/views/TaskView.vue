<template>
  <div class="task-manager">
    <!-- 顶部导航栏 -->
    <header class="task-header">
      <div class="header-left">
        <h1>📅 智能任务管理</h1>
      </div>
      <div class="header-center">
        <div class="view-switcher">
          <button 
            v-for="v in ['list', 'week', 'month']" 
            :key="v"
            :class="['view-btn', { active: view === v }]"
            @click="changeView(v)"
          >
            {{ v === 'list' ? '列表' : v === 'week' ? '周' : '月' }}
          </button>
        </div>
      </div>
      <div class="header-right">
        <button class="btn btn-secondary" @click="goToChat">
          💬 智能对话
        </button>
        <button class="btn btn-secondary" @click="goToUpload">
          📁 文档上传
        </button>
        <button class="btn btn-primary" @click="showCreateModal = true">
          + 创建任务
        </button>
      </div>
    </header>
    
    <!-- 主要内容区 -->
    <main class="task-main">
      <!-- 侧边栏 -->
      <aside class="task-sidebar">
        <!-- 日历导航 -->
        <div class="sidebar-section">
          <h3>日历导航</h3>
          <div class="calendar-nav">
            <button class="nav-btn" @click="previousMonth">◀</button>
            <h4>{{ currentYear }}年{{ currentMonth + 1 }}月</h4>
            <button class="nav-btn" @click="nextMonth">▶</button>
          </div>
          <div class="month-grid">
            <div class="weekdays">
              <div v-for="day in weekdays" :key="day" class="weekday">{{ day }}</div>
            </div>
            <div class="days">
              <div 
                v-for="(day, index) in monthDays" 
                :key="index"
                :class="['day', { 'today': isToday(day), 'other-month': day.month !== currentMonth, 'active': isSameDate(day, selectedDate) }]"
                @click="selectDate(day)"
              >
                {{ day.date }}
              </div>
            </div>
          </div>
        </div>
        
        <!-- 分类统计 -->
        <div class="sidebar-section">
          <h3>任务分类</h3>
          <div class="category-list">
            <div class="category-item" v-for="cat in categories" :key="cat.id">
              <span class="category-color" :class="cat.key"></span>
              <span class="category-name">{{ cat.name }}</span>
              <span class="category-count">{{ cat.count }}</span>
            </div>
          </div>
        </div>
        
        <!-- 任务统计 -->
        <div class="sidebar-section">
          <h3>任务统计</h3>
          <div class="stats-grid">
            <div class="stat-item">
              <span class="stat-label">待处理</span>
              <span class="stat-value">{{ pendingCount }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">处理完</span>
              <span class="stat-value">{{ completedCount }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">本周</span>
              <span class="stat-value">{{ thisWeekCount }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">本月</span>
              <span class="stat-value">{{ thisMonthCount }}</span>
            </div>
          </div>
        </div>
      </aside>
      
      <!-- 主视图 -->
      <section class="task-content">
        <!-- 列表视图 -->
        <div v-if="view === 'list'" class="list-view">
          <div class="list-header">
            <h2>{{ viewTitle }}</h2>
            <div class="list-actions">
              <button class="btn btn-small" @click="showToday">今天</button>
              <button class="btn btn-small" @click="previousView">{{ view === 'day' ? '昨天' : view === 'week' ? '上周' : '上月' }}</button>
              <button class="btn btn-small" @click="nextView">{{ view === 'day' ? '明天' : view === 'week' ? '下周' : '下月' }}</button>
            </div>
          </div>
          
          <div class="task-list">
            <div 
              v-for="event in events" 
              :key="event.id"
              class="task-card"
              :class="[event.category, `priority-${event.priority}`, `status-${event.status.toLowerCase()}`]"
              @click="showTaskDetail(event)"
            >
              <div class="task-card-header">
                <div class="task-time">{{ event.time }}</div>
                <div class="task-status" :class="`status-${event.status.toLowerCase()}`">
                  {{ event.status === 'PENDING' ? '待处理' : '处理完' }}
                </div>
              </div>
              <h3 class="task-title">{{ event.title }}</h3>
              <div class="task-meta">
                <span class="task-category" :class="event.category">{{ getCategoryName(event.category) }}</span>
                <span class="task-priority" :class="`priority-${event.priority}`">
                  {{ event.priority === 'HIGH' ? '高' : event.priority === 'MEDIUM' ? '中' : '低' }}
                </span>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 周视图 -->
        <div v-else-if="view === 'week'" class="week-view">
          <div class="week-header">
            <h2>{{ viewTitle }}</h2>
            <div class="week-actions">
              <button class="btn btn-small" @click="showToday">今天</button>
              <button class="btn btn-small" @click="previousView">上周</button>
              <button class="btn btn-small" @click="nextView">下周</button>
            </div>
          </div>
          
          <div class="week-grid">
            <!-- 表格布局 -->
            <div class="calendar-table">
              <!-- 表头：时间+日期 -->
              <div class="table-header">
                <div class="time-header-cell"></div>
                <div 
                  v-for="(day, index) in weekDays" 
                  :key="index"
                  class="date-header-cell"
                >
                  <div class="day-name">{{ day.dayName }}</div>
                  <div class="day-date" :class="{ today: isToday(day) }">{{ day.date }}</div>
                </div>
              </div>
              
              <!-- 表格内容 -->
              <div class="table-body">
                <!-- 显示7点到23点 -->
                <div 
                  v-for="hour in Array.from({length: 17}, (_, i) => i + 7)" 
                  :key="hour" 
                  class="table-row"
                >
                  <!-- 时间单元格 -->
                  <div class="time-cell">
                    {{ hour }}:00
                  </div>
                  
                  <!-- 每天的事件单元格 -->
                  <div 
                    v-for="(day, dayIndex) in weekDays" 
                    :key="dayIndex"
                    class="event-cell"
                  >
                    <!-- 该时间段的事件 -->
                    <div 
                      v-for="event in getHourEvents(day, hour)" 
                      :key="event.id"
                      class="event-card"
                      :class="[`priority-${event.priority}`, `status-${event.status.toLowerCase()}`]"
                      :style="{ background: getCategoryColor(event.category) }"
                      @click="showTaskDetail(event)"
                    >
                      <div class="event-time">{{ event.time.split(' - ')[0] }}</div>
                      <div class="event-title">{{ event.title }}</div>
                      <div class="event-status" :class="`status-${event.status.toLowerCase()}`">
                        {{ event.status === 'PENDING' ? '待处理' : '处理完' }}
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 月视图 -->
        <div v-else-if="view === 'month'" class="month-view">
          <div class="month-header">
            <h2>{{ viewTitle }}</h2>
            <div class="month-actions">
              <button class="btn btn-small" @click="showToday">今天</button>
              <button class="btn btn-small" @click="previousView">上月</button>
              <button class="btn btn-small" @click="nextView">下月</button>
            </div>
          </div>
          
          <div class="month-view-grid">
            <!-- 星期标题 -->
            <div class="month-weekdays">
              <div v-for="day in weekdays" :key="day" class="month-weekday">{{ day }}</div>
            </div>
            
            <!-- 日期网格 -->
            <div class="month-days-grid">
              <div 
                v-for="(day, index) in monthDays" 
                :key="index"
                :class="['month-day', { 'today': isToday(day), 'other-month': day.month !== currentMonth }]"
              >
                <div class="month-day-number">{{ day.date }}</div>
                <div class="month-day-events">
                  <div 
                    v-for="event in getDayEvents(day)" 
                    :key="event.id"
                    class="event-dot"
                    :class="event.category"
                    :title="event.title"
                    @click="showTaskDetail(event)"
                  ></div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>
    </main>
    
    <!-- 创建/编辑任务弹窗 -->
    <div v-if="showCreateModal || showEditModal" class="modal-overlay" @click="closeModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h2>{{ showEditModal ? '编辑任务' : '创建任务' }}</h2>
          <button class="btn-close" @click="closeModal">×</button>
        </div>
        
        <form @submit.prevent="submitTask" class="task-form">
          <div class="form-group">
            <label>任务标题 <span class="required">*</span></label>
            <input 
              type="text" 
              v-model="form.title" 
              placeholder="请输入任务标题" 
              required
            >
          </div>
          
          <div class="form-group">
            <label>任务描述</label>
            <textarea 
              v-model="form.description" 
              placeholder="请输入任务描述"
              rows="4"
            ></textarea>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label>开始时间 <span class="required">*</span></label>
              <input 
                type="datetime-local" 
                v-model="form.startTime" 
                required
              >
            </div>
            
            <div class="form-group">
              <label>结束时间 <span class="required">*</span></label>
              <input 
                type="datetime-local" 
                v-model="form.endTime" 
                required
              >
            </div>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label>优先级 <span class="required">*</span></label>
              <select v-model="form.priority" required>
                <option value="HIGH">高</option>
                <option value="MEDIUM">中</option>
                <option value="LOW">低</option>
              </select>
            </div>
            
            <div class="form-group">
              <label>分类 <span class="required">*</span></label>
              <select v-model="form.category" required>
                <option value="work">工作</option>
                <option value="personal">个人</option>
                <option value="family">家庭</option>
                <option value="important">重要</option>
              </select>
            </div>
          </div>
          
          <div class="form-actions">
            <button type="button" class="btn btn-secondary" @click="closeModal">取消</button>
            <button type="submit" class="btn btn-primary" :disabled="isSubmitting">
              {{ isSubmitting ? '提交中...' : '保存' }}
            </button>
          </div>
        </form>
      </div>
    </div>
    
    <!-- 任务详情弹窗 -->
    <div v-if="showDetailModal" class="modal-overlay" @click="closeDetailModal">
      <div class="modal-content task-detail-modal" @click.stop>
        <div class="modal-header">
          <h2 class="modal-title">任务详情</h2>
          <button class="btn-close" @click="closeDetailModal">×</button>
        </div>
        
        <div class="task-detail-content">
          <div class="detail-section">
            <div class="detail-label">任务标题</div>
            <div class="detail-value detail-title">{{ selectedTask?.title }}</div>
          </div>
          
          <div class="detail-section">
            <div class="detail-label">任务描述</div>
            <div class="detail-value detail-description">{{ selectedTask?.description || '无描述' }}</div>
          </div>
          
          <div class="detail-row">
            <div class="detail-section">
              <div class="detail-label">开始时间</div>
              <div class="detail-value">{{ formatFullDateTime(selectedTask?.startTime) }}</div>
            </div>
            
            <div class="detail-section">
              <div class="detail-label">结束时间</div>
              <div class="detail-value">{{ formatFullDateTime(selectedTask?.endTime) }}</div>
            </div>
          </div>
          
          <div class="detail-row">
            <div class="detail-section">
              <div class="detail-label">优先级</div>
              <div class="detail-value">
                <span class="priority-badge" :class="`priority-${selectedTask?.priority}`">
                  {{ selectedTask?.priority === 'HIGH' ? '高' : selectedTask?.priority === 'MEDIUM' ? '中' : '低' }}
                </span>
              </div>
            </div>
            
            <div class="detail-section">
              <div class="detail-label">状态</div>
              <div class="detail-value">
                <span class="status-badge" :class="`status-${selectedTask?.status.toLowerCase()}`">
                  {{ selectedTask?.status === 'PENDING' ? '待处理' : '处理完' }}
                </span>
              </div>
            </div>
          </div>
          
          <div class="detail-section">
            <div class="detail-label">分类</div>
            <div class="detail-value">
              <span class="category-badge" :class="selectedTask?.category">
                {{ getCategoryName(selectedTask?.category) }}
              </span>
            </div>
          </div>
        </div>
        
        <div class="detail-actions">
          <button type="button" class="btn btn-secondary" @click="editTask">编辑任务</button>
          <button type="button" class="btn btn-danger" @click="deleteTask">删除任务</button>
          <button type="button" class="btn btn-primary" @click="closeDetailModal">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'TaskView',
  data() {
    return {
      view: 'list', // 默认列表视图
      currentDate: new Date(),
      selectedDate: new Date(),
      currentMonth: new Date().getMonth(),
      currentYear: new Date().getFullYear(),
      weekdays: ['一', '二', '三', '四', '五', '六', '日'],
      monthDays: [],
      weekDays: [],
      dayEvents: [],
      showCreateModal: false,
      showEditModal: false,
      showDetailModal: false,
      isSubmitting: false,
      isLoading: false,
      selectedTask: null,
      form: {
        id: null,
        title: '',
        description: '',
        startTime: '',
        endTime: '',
        priority: 'MEDIUM',
        category: 'work'
      },
      // 从API获取的事件数据
      events: [],
      // 分类数据
      categories: [
        { id: 1, key: 'work', name: '工作', count: 0 },
        { id: 2, key: 'personal', name: '个人', count: 0 },
        { id: 3, key: 'family', name: '家庭', count: 0 },
        { id: 4, key: 'important', name: '重要', count: 0 }
      ]
    }
  },
  mounted() {
    this.updateCalendar();
    this.updateDayEvents();
  },
  computed: {
    viewTitle() {
      if (this.view === 'day') {
        return `${this.selectedDate.getFullYear()}年${this.selectedDate.getMonth() + 1}月${this.selectedDate.getDate()}日`;
      } else if (this.view === 'week' && this.weekDays.length > 0) {
        const start = this.weekDays[0];
        const end = this.weekDays[6];
        return `${start.year}年${start.month + 1}月${start.date}日 - ${end.year}年${end.month + 1}月${end.date}日`;
      } else if (this.view === 'list') {
        return '所有任务';
      } else {
        return `${this.currentYear}年${this.currentMonth + 1}月`;
      }
    },
    // 任务统计
    pendingCount() {
      return this.events.filter(event => event.status === 'PENDING').length;
    },
    completedCount() {
      return this.events.filter(event => event.status === 'COMPLETED').length;
    },
    thisWeekCount() {
      const now = new Date();
      const weekStart = new Date(now);
      weekStart.setDate(weekStart.getDate() - weekStart.getDay());
      weekStart.setHours(0, 0, 0, 0);
      
      const weekEnd = new Date(weekStart);
      weekEnd.setDate(weekStart.getDate() + 6);
      weekEnd.setHours(23, 59, 59, 999);
      
      return this.events.filter(event => {
        const eventDate = new Date(event.startTime);
        return eventDate >= weekStart && eventDate <= weekEnd;
      }).length;
    },
    thisMonthCount() {
      return this.events.filter(event => {
        const eventDate = new Date(event.startTime);
        return eventDate.getMonth() === this.currentMonth && eventDate.getFullYear() === this.currentYear;
      }).length;
    }
  },
  methods: {
    // 返回聊天页面
    goToChat() {
      this.$router.push('/chat');
    },
    
    // 返回上传页面
    goToUpload() {
      this.$router.push('/');
    },
    
    // 更新日历
    updateCalendar() {
      this.generateMonthDays();
      this.generateWeekDays();
    },
    
    // 更新视图
    async updateView() {
      this.updateCalendar();
      await this.updateDayEvents();
    },
    
    // 生成月历天数
    generateMonthDays() {
      const firstDay = new Date(this.currentYear, this.currentMonth, 1);
      const lastDay = new Date(this.currentYear, this.currentMonth + 1, 0);
      
      // 2026年1月1日实际是周四，firstDay.getDay()返回4
      // 计算月历的起始日期，确保日历网格正确显示
      // 中文日历显示顺序：一 二 三 四 五 六 日
      // 月历需要显示6行7列，共42个格子
      const startDate = new Date(firstDay);
      const dayOfWeek = firstDay.getDay();
      
      // 计算需要减去的天数：确保日历从星期一开始显示
      // 如果是周一（dayOfWeek=1），减去0天
      // 如果是周二（dayOfWeek=2），减去1天
      // 如果是周三（dayOfWeek=3），减去2天
      // 如果是周四（dayOfWeek=4），减去3天
      // 如果是周五（dayOfWeek=5），减去4天
      // 如果是周六（dayOfWeek=6），减去5天
      // 如果是周日（dayOfWeek=0），减去6天
      const daysToSubtract = dayOfWeek === 0 ? 6 : dayOfWeek - 1;
      startDate.setDate(startDate.getDate() - daysToSubtract);
      
      const days = [];
      for (let i = 0; i < 42; i++) {
        const day = new Date(startDate);
        day.setDate(startDate.getDate() + i);
        days.push({
          date: day.getDate(),
          month: day.getMonth(),
          year: day.getFullYear(),
          day: day.getDay()
        });
      }
      this.monthDays = days;
    },
    
    // 生成周历天数
    generateWeekDays() {
      // 计算本周的第一天（星期一）
      const startDate = new Date(this.selectedDate);
      const dayOfWeek = startDate.getDay();
      // 如果是周日，减去6天得到上周一
      // 如果是其他天，减去dayOfWeek-1天得到本周一
      const daysToSubtract = dayOfWeek === 0 ? 6 : dayOfWeek - 1;
      startDate.setDate(startDate.getDate() - daysToSubtract);
      
      const days = [];
      for (let i = 0; i < 7; i++) {
        const day = new Date(startDate);
        day.setDate(startDate.getDate() + i);
        days.push({
          date: day.getDate(),
          month: day.getMonth(),
          year: day.getFullYear(),
          day: day.getDay(),
          dayName: this.weekdays[i], // 使用数组索引直接获取星期名称
          fullDate: day
        });
      }
      this.weekDays = days;
    },
    
    // 获取任务列表
    async fetchTasks() {
      this.isLoading = true;
      try {
        // 构建查询参数
        let startDate, endDate;
        
        if (this.view === 'day') {
          // 日视图：仅当天
          startDate = new Date(this.selectedDate);
          startDate.setHours(0, 0, 0, 0);
          endDate = new Date(this.selectedDate);
          endDate.setHours(23, 59, 59, 999);
        } else if (this.view === 'week') {
          // 周视图：本周的第一天（周一）到最后一天（周日）
          const weekStart = new Date(this.selectedDate);
          // getDay()返回0（周日）到6（周六），所以需要调整计算逻辑
          // 如果是周一到周六，减去getDay()-1天；如果是周日，减去6天
          const daysToSubtract = weekStart.getDay() === 0 ? 6 : weekStart.getDay() - 1;
          weekStart.setDate(weekStart.getDate() - daysToSubtract);
          weekStart.setHours(0, 0, 0, 0);
          
          const weekEnd = new Date(weekStart);
          weekEnd.setDate(weekStart.getDate() + 6);
          weekEnd.setHours(23, 59, 59, 999);
          
          startDate = weekStart;
          endDate = weekEnd;
        } else if (this.view === 'month') {
          // 月视图：本月的第一天到最后一天
          const monthStart = new Date(this.currentYear, this.currentMonth, 1);
          monthStart.setHours(0, 0, 0, 0);
          
          const monthEnd = new Date(this.currentYear, this.currentMonth + 1, 0);
          monthEnd.setHours(23, 59, 59, 999);
          
          startDate = monthStart;
          endDate = monthEnd;
        } else {
          // 列表视图：获取所有任务
          startDate = new Date(0); // 从1970年开始
          endDate = new Date();
          endDate.setFullYear(endDate.getFullYear() + 1); // 到明年结束
        }
        
        // 格式化日期为ISO 8601格式，兼容Java LocalDateTime (yyyy-MM-dd'T'HH:mm:ss)
        const formatDate = (date) => {
          const year = date.getFullYear();
          const month = String(date.getMonth() + 1).padStart(2, '0');
          const day = String(date.getDate()).padStart(2, '0');
          const hours = String(date.getHours()).padStart(2, '0');
          const minutes = String(date.getMinutes()).padStart(2, '0');
          const seconds = String(date.getSeconds()).padStart(2, '0');
          return `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`;
        };
        
        const startStr = formatDate(startDate);
        const endStr = formatDate(endDate);
        
        // 调用API获取任务列表
        const token = localStorage.getItem('token');
        const response = await fetch(`/api/task/list?startTime=${startStr}&endTime=${endStr}`, {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        });
        
        const result = await response.json();
        if (result.success) {
          // 将后端整数转换为前端所需的字符串格式
          const mapPriorityFromInt = (priorityInt) => {
            const priorityMap = {
              0: 'LOW',
              1: 'MEDIUM',
              2: 'HIGH'
            };
            return priorityMap[priorityInt] || 'MEDIUM';
          };
          
          const mapStatusFromInt = (statusInt) => {
            // 匹配后端状态：0-未开始，1-已完成
            const statusMap = {
              0: 'PENDING',
              1: 'COMPLETED'
            };
            return statusMap[statusInt] || 'PENDING';
          };
          
          const mapCategoryFromStr = (category) => {
            // 处理数字或字符串分类
            const categoryMap = {
              0: 'work',
              1: 'personal',
              2: 'family',
              3: 'important',
              'work': 'work',
              'personal': 'personal',
              'family': 'family',
              'important': 'important'
            };
            return categoryMap[category] || 'work';
          };
          
          // 转换数据格式，适应前端需求
        this.events = result.data.map(task => {
          // 解析后端返回的LocalDateTime格式 (yyyy-MM-dd'T'HH:mm:ss)
          // 兼容带时区和不带时区的格式
          const parseLocalDateTime = (datetimeStr) => {
            // 如果是LocalDateTime格式（不带时区），添加时区信息
            if (datetimeStr && !datetimeStr.includes('+') && !datetimeStr.includes('Z')) {
              return new Date(datetimeStr);
            }
            // 如果已经带有时区信息，直接解析
            return new Date(datetimeStr.replace('+00:00', 'Z'));
          };
          const startDate = parseLocalDateTime(task.startTime);
          const endDate = parseLocalDateTime(task.endTime);
          
          // 调试信息，方便查看转换后的时间
          console.log('UTC时间:', task.startTime, '本地时间:', startDate.toString());
          console.log('本地日期:', startDate.getDate());
          // 处理后端可能返回的大写Category字段
          const originalCategory = task.Category || task.category;
          console.log('原始category值:', originalCategory, '类型:', typeof originalCategory);
          
          const mappedCategory = mapCategoryFromStr(originalCategory);
          console.log('映射后的category:', mappedCategory);
          
          return {
            id: task.id,
            userId: task.userId,
            title: task.title,
            time: this.formatEventTime(task.startTime, task.endTime),
            startTime: startDate,
            endTime: endDate,
            category: mappedCategory,
            description: task.description,
            priority: mapPriorityFromInt(task.priority),
            status: mapStatusFromInt(task.status)
          };
        });
          
          // 更新dayEvents，确保日视图能显示事件
          this.dayEvents = this.events;
          
          // 更新分类统计
          this.updateCategoryCounts();
        } else {
          console.error('获取任务列表失败:', result.errorMsg);
          this.events = [];
        }
      } catch (error) {
        console.error('获取任务列表失败:', error);
        this.events = [];
      } finally {
        this.isLoading = false;
      }
    },
    
    // 更新分类统计
    updateCategoryCounts() {
      this.categories.forEach(category => {
        category.count = this.events.filter(event => event.category === category.key).length;
      });
    },
    
    // 格式化事件时间
    formatEventTime(startTime, endTime) {
      const start = new Date(startTime);
      const end = new Date(endTime);
      
      const startHour = start.getHours().toString().padStart(2, '0');
      const startMinute = start.getMinutes().toString().padStart(2, '0');
      const endHour = end.getHours().toString().padStart(2, '0');
      const endMinute = end.getMinutes().toString().padStart(2, '0');
      
      return `${startHour}:${startMinute} - ${endHour}:${endMinute}`;
    },
    
    // 生成日视图事件
    async updateDayEvents() {
      // 从后端获取数据
      await this.fetchTasks();
      this.dayEvents = this.events;
    },
    
    // 获取某天的事件
    getDayEvents(day) {
      // 从API获取的事件中筛选某天的事件
      return this.events.filter(event => {
        // 直接使用事件的Date对象
        const eventDate = event.startTime;
        
        // 关键修复：根据事件的本地时间创建新的Date对象
        // 这样可以确保事件的日期与周历天数的日期一致
        const localEventDate = new Date(
          eventDate.getFullYear(),
          eventDate.getMonth(),
          eventDate.getDate()
        );
        
        // 根据day的日期创建新的Date对象
        const localDayDate = new Date(
          day.year,
          day.month,
          day.date
        );
        
        // 比较两个日期对象是否为同一天
        return localEventDate.getTime() === localDayDate.getTime();
      });
    },
    
    // 获取指定日期和小时的事件
    getHourEvents(day, hour) {
      // 获取当天的所有事件
      const dayEvents = this.getDayEvents(day);
      
      // 筛选出指定小时的事件
      const hourEvents = dayEvents.filter(event => {
        const startDate = event.startTime;
        return startDate.getHours() === hour;
      });
      
      console.log('getHourEvents返回的事件列表:', hourEvents);
      return hourEvents;
    },
    
    // 获取事件样式
    getEventStyle(event, day = null) {
      // 直接使用event中的Date对象
      const startDate = event.startTime;
      const endDate = event.endTime;
      
      // 获取事件的开始时间（小时和分钟）
      const startHour = startDate.getHours();
      const startMinute = startDate.getMinutes();
      
      // 获取事件的结束时间（小时和分钟）
      const endHour = endDate.getHours();
      const endMinute = endDate.getMinutes();
      
      // 计算事件的开始时间（分钟）
      const startTotalMinutes = startHour * 60 + startMinute;
      
      // 计算事件的结束时间（分钟）
      const endTotalMinutes = endHour * 60 + endMinute;
      
      // 计算事件的持续时间（分钟）
      const durationMinutes = endTotalMinutes - startTotalMinutes;
      
      // 计算事件的垂直位置
      // 每个小时对应40px高度，从0点开始计算
      const topPosition = startTotalMinutes * (40 / 60);
      
      // 计算事件的高度
      const height = durationMinutes * (40 / 60);
      
      // 确保高度至少为30px，便于点击
      const finalHeight = Math.max(height, 30);
      
      // 返回计算好的样式
      return {
        top: `${topPosition}px`,
        height: `${finalHeight}px`,
        position: 'absolute',
        left: '5px',
        right: '5px',
        zIndex: 10
      };
    },
    
    // 获取分类名称
    getCategoryName(categoryKey) {
      const category = this.categories.find(cat => cat.key === categoryKey);
      return category ? category.name : categoryKey;
    },
    
    // 获取分类颜色 - 匹配任务分类图片
    getCategoryColor(category) {
      console.log('getCategoryColor被调用，category:', category);
      // 匹配图片中的分类颜色：工作-蓝色，个人-绿色，家庭-橙色，重要-红色
      const categoryColors = {
        work: '#2196F3', // 工作 - 蓝色
        personal: '#4CAF50', // 个人 - 绿色
        family: '#FF9800', // 家庭 - 橙色
        important: '#F44336' // 重要 - 红色
      };
      const color = categoryColors[category] || categoryColors.work;
      console.log('返回的颜色:', color);
      return color;
    },
    
    // 前一个月
    previousMonth() {
      if (this.currentMonth === 0) {
        this.currentMonth = 11;
        this.currentYear--;
      } else {
        this.currentMonth--;
      }
      this.selectedDate = new Date(this.currentYear, this.currentMonth, 1);
      this.updateCalendar();
    },
    
    // 后一个月
    nextMonth() {
      if (this.currentMonth === 11) {
        this.currentMonth = 0;
        this.currentYear++;
      } else {
        this.currentMonth++;
      }
      this.selectedDate = new Date(this.currentYear, this.currentMonth, 1);
      this.updateCalendar();
    },
    
    // 前一个视图
    async previousView() {
      if (this.view === 'day') {
        this.selectedDate.setDate(this.selectedDate.getDate() - 1);
      } else if (this.view === 'week') {
        this.selectedDate.setDate(this.selectedDate.getDate() - 7);
      } else if (this.view === 'month') {
        this.previousMonth();
      }
      await this.updateView();
    },
    
    // 后一个视图
    async nextView() {
      if (this.view === 'day') {
        this.selectedDate.setDate(this.selectedDate.getDate() + 1);
      } else if (this.view === 'week') {
        this.selectedDate.setDate(this.selectedDate.getDate() + 7);
      } else if (this.view === 'month') {
        this.nextMonth();
      }
      await this.updateView();
    },
    
    // 显示今天
    async showToday() {
      this.selectedDate = new Date();
      this.currentMonth = this.selectedDate.getMonth();
      this.currentYear = this.selectedDate.getFullYear();
      await this.updateView();
    },
    
    // 选择日期
    async selectDate(day) {
      this.selectedDate = new Date(day.year, day.month, day.date);
      this.currentMonth = day.month;
      this.currentYear = day.year;
      await this.updateView();
    },
    
    // 是否是今天
    isToday(day) {
      const today = new Date();
      return day.date === today.getDate() && 
             day.month === today.getMonth() && 
             day.year === today.getFullYear();
    },
    
    // 是否是同一天
    isSameDate(day1, day2) {
      return day1.date === day2.date && 
             day1.month === day2.month && 
             day1.year === day2.year;
    },
    
    // 切换视图
    async changeView(v) {
      this.view = v;
      await this.updateView();
    },
    
    // 关闭创建/编辑弹窗
    closeModal() {
      this.showCreateModal = false;
      this.showEditModal = false;
      this.resetForm();
    },
    
    // 重置表单
    resetForm() {
      this.form = {
        id: null,
        title: '',
        description: '',
        startTime: '',
        endTime: '',
        priority: 'MEDIUM',
        category: 'work'
      };
    },
    
    // 显示任务详情
    showTaskDetail(event) {
      this.selectedTask = event;
      this.showDetailModal = true;
    },
    
    // 关闭任务详情弹窗
    closeDetailModal() {
      this.showDetailModal = false;
      this.selectedTask = null;
    },
    
    // 编辑任务
    editTask() {
      if (this.selectedTask) {
        // 填充表单数据
        this.form = {
          id: this.selectedTask.id,
          title: this.selectedTask.title,
          description: this.selectedTask.description || '',
          startTime: this.formatDateTimeLocal(this.selectedTask.startTime),
          endTime: this.formatDateTimeLocal(this.selectedTask.endTime),
          priority: this.selectedTask.priority,
          category: this.selectedTask.category
        };
        
        // 关闭详情弹窗，打开编辑弹窗
        this.showDetailModal = false;
        this.showEditModal = true;
      }
    },
    
    // 删除任务
    deleteTask() {
      if (this.selectedTask) {
        if (confirm('确定要删除这个任务吗？')) {
          // 调用删除任务的API
          this.deleteTaskApi(this.selectedTask.id)
            .then(() => {
              // 删除成功后，更新事件列表
              this.updateView();
              this.closeDetailModal();
              alert('任务删除成功！');
            })
            .catch(error => {
              console.error('删除任务失败:', error);
              alert('删除任务失败，请稍后重试！');
            });
        }
      }
    },
    
    // 格式化日期时间为datetime-local格式
    formatDateTimeLocal(date) {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      
      return `${year}-${month}-${day}T${hours}:${minutes}`;
    },
    
    // 格式化完整日期时间
    formatFullDateTime(timestamp) {
      if (!timestamp) return '';
      const date = new Date(timestamp);
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      });
    },
    
    // 删除任务API调用
    async deleteTaskApi(taskId) {
      try {
        // 调用API删除任务
        const response = await fetch(`/api/task/${taskId}`, {
          method: 'DELETE',
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('token')}`
          }
        });
        
        const result = await response.json();
        if (!result.success) {
          throw new Error(result.errorMsg || '删除任务失败');
        }
      } catch (error) {
        console.error('删除任务失败:', error);
        throw error;
      }
    },
    
    // 提交任务 (支持创建和编辑)
    async submitTask() {
      this.isSubmitting = true;
      try {
        // 转换表单数据格式为ISO 8601格式，兼容Java LocalDateTime (yyyy-MM-dd'T'HH:mm:ss)
        const formatTaskDate = (datetimeLocal) => {
          // datetimeLocal格式为：2026-01-13T14:30
          const date = new Date(datetimeLocal);
          const year = date.getFullYear();
          const month = String(date.getMonth() + 1).padStart(2, '0');
          const day = String(date.getDate()).padStart(2, '0');
          const hours = String(date.getHours()).padStart(2, '0');
          const minutes = String(date.getMinutes()).padStart(2, '0');
          const seconds = '00'; // 固定为00秒
          return `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`;
        };
        
        // 将前端表单值转换为后端需要的整数类型
        const mapPriority = (priorityStr) => {
          const priorityMap = {
            'LOW': 0,
            'MEDIUM': 1,
            'HIGH': 2
          };
          return priorityMap[priorityStr] || 1; // 默认中优先级
        };
        
        // 获取当前用户ID，这里假设从localStorage获取
        const userId = localStorage.getItem('userId') || 'default_user';
        
        const taskData = {
          userId: userId,
          title: this.form.title,
          description: this.form.description,
          // 将HTML5 datetime-local格式转换为后端需要的格式
          startTime: formatTaskDate(this.form.startTime),
          endTime: formatTaskDate(this.form.endTime),
          // 优先级：转换为整数 (0-低，1-中，2-高)
          priority: mapPriority(this.form.priority),
          category: this.form.category,
          // 状态：转换为整数 (0-未开始，2-已完成)
          status: 0 // 新建/编辑任务默认为未开始
        };
        
        let response;
        if (this.form.id) {
          // 编辑任务
          response = await fetch(`/api/task/${this.form.id}`, {
            method: 'PUT',
            headers: {
              'Content-Type': 'application/json',
              'Authorization': `Bearer ${localStorage.getItem('token')}`
            },
            body: JSON.stringify(taskData)
          });
        } else {
          // 创建任务
          response = await fetch('/api/task', {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json',
              'Authorization': `Bearer ${localStorage.getItem('token')}`
            },
            body: JSON.stringify(taskData)
          });
        }
        
        const result = await response.json();
        if (result.success) {
          this.closeModal();
          this.updateView(); // 更新视图，重新获取任务列表
        } else {
          alert(result.errorMsg || '操作失败，请稍后重试');
        }
      } catch (error) {
        console.error('操作失败:', error);
        alert('网络错误，请稍后重试');
      } finally {
        this.isSubmitting = false;
      }
    }
  }
}
</script>

<style scoped>
/* 全局样式 */
.task-manager {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  display: flex;
  flex-direction: column;
}

/* 顶部导航栏 */
.task-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  padding: 1rem 2rem;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: sticky;
  top: 0;
  z-index: 100;
}

.task-header h1 {
  margin: 0;
  font-size: 1.5rem;
  color: #333;
  font-weight: 600;
}

/* 视图切换器 */
.view-switcher {
  display: flex;
  background: #f0f0f0;
  border-radius: 25px;
  padding: 5px;
}

.view-btn {
  padding: 10px 20px;
  border: none;
  background: transparent;
  border-radius: 20px;
  cursor: pointer;
  font-weight: 600;
  color: #666;
  transition: all 0.3s ease;
  margin: 0 2px;
}

.view-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.view-btn:hover:not(.active) {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

/* 按钮样式 */
.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 25px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
  font-size: 0.9rem;
  margin-left: 10px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.5);
}

.btn-secondary {
  background: white;
  color: #666;
  border: 1px solid #ddd;
}

.btn-secondary:hover {
  background: #f8f9fa;
  border-color: #667eea;
  color: #667eea;
}

.btn-small {
  padding: 6px 12px;
  font-size: 0.8rem;
  margin-left: 5px;
}

/* 主要内容区 */
.task-main {
  flex: 1;
  display: flex;
  gap: 2rem;
  padding: 2rem;
  max-width: 1600px;
  margin: 0 auto;
  width: 100%;
}

/* 侧边栏 */
.task-sidebar {
  width: 300px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 15px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  padding: 1rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
  max-height: calc(100vh - 120px);
  overflow: hidden;
}

.sidebar-section h3 {
  margin: 0 0 1rem 0;
  font-size: 1.1rem;
  color: #333;
  font-weight: 600;
  border-bottom: 2px solid #667eea;
  padding-bottom: 0.5rem;
}

/* 日历导航 */
.calendar-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 1rem;
  padding: 0.75rem;
  background: #f8f9fa;
  border-radius: 10px;
}

.calendar-nav h4 {
  margin: 0;
  font-size: 1rem;
  color: #333;
}

.nav-btn {
  background: white;
  border: 1px solid #ddd;
  border-radius: 50%;
  width: 35px;
  height: 35px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.nav-btn:hover {
  background: #667eea;
  color: white;
  border-color: #667eea;
}

/* 月历网格 */
.month-grid {
  width: 100%;
}

.weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
  margin-bottom: 8px;
}

.weekday {
  text-align: center;
  font-size: 0.8rem;
  font-weight: 600;
  color: #666;
  padding: 8px 0;
}

.days {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
}

.day {
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 0.9rem;
  color: #333;
}

.day:hover {
  background: rgba(102, 126, 234, 0.1);
}

.day.today {
  background: #667eea;
  color: white;
  font-weight: 600;
}

.day.other-month {
  color: #ccc;
}

.day.active {
  background: rgba(102, 126, 234, 0.2);
  border: 2px solid #667eea;
}

/* 分类列表 */
.category-list {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.75rem;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 8px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.2s ease;
  justify-content: space-between;
  font-size: 0.9rem;
}

.category-item:hover {
  background: rgba(102, 126, 234, 0.1);
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.15);
}

.category-color {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  flex-shrink: 0;
}

.category-color.work {
  background: linear-gradient(135deg, #2196F3 0%, #1976D2 100%);
}

.category-color.personal {
  background: linear-gradient(135deg, #4CAF50 0%, #388E3C 100%);
}

.category-color.family {
  background: linear-gradient(135deg, #FF9800 0%, #F57C00 100%);
}

.category-color.important {
  background: linear-gradient(135deg, #F44336 0%, #D32F2F 100%);
}

.category-name {
  flex: 1;
  font-weight: 500;
  color: #333;
}

.category-count {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: 600;
}

/* 统计网格 */
.stats-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.5rem;
}

.stat-item {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  padding: 0.75rem;
  border-radius: 10px;
  text-align: center;
  border: 1px solid rgba(102, 126, 234, 0.2);
}

.stat-label {
  display: block;
  font-size: 0.75rem;
  color: #666;
  margin-bottom: 0.25rem;
}

.stat-value {
  display: block;
  font-size: 1.25rem;
  font-weight: 700;
  color: #667eea;
}

/* 主内容区 */
.task-content {
  flex: 1;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 15px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  padding: 2rem;
  overflow: hidden;
}

/* 列表视图 */
.list-view h2 {
  margin: 0 0 1.5rem 0;
  font-size: 1.5rem;
  color: #333;
  font-weight: 600;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  overflow-y: auto;
  max-height: calc(100vh - 300px);
}

/* 任务卡片 */
.task-card {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border-left: 4px solid transparent;
  cursor: pointer;
}

.task-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}

.task-card.work {
  border-left-color: #2196F3;
  background: linear-gradient(135deg, rgba(33, 150, 243, 0.05) 0%, rgba(33, 150, 243, 0.02) 100%);
}

.task-card.personal {
  border-left-color: #4CAF50;
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.05) 0%, rgba(76, 175, 80, 0.02) 100%);
}

.task-card.family {
  border-left-color: #FF9800;
  background: linear-gradient(135deg, rgba(255, 152, 0, 0.05) 0%, rgba(255, 152, 0, 0.02) 100%);
}

.task-card.important {
  border-left-color: #F44336;
  background: linear-gradient(135deg, rgba(244, 67, 54, 0.05) 0%, rgba(244, 67, 54, 0.02) 100%);
}

.task-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.75rem;
}

.task-time {
  font-size: 0.85rem;
  color: #666;
  font-weight: 500;
}

.task-status {
  font-size: 0.75rem;
  font-weight: 600;
  padding: 4px 12px;
  border-radius: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.task-status.status-pending {
  background: rgba(255, 193, 7, 0.2);
  color: #FFC107;
}

.task-status.status-completed {
  background: rgba(76, 175, 80, 0.2);
  color: #4CAF50;
}

.task-title {
  margin: 0 0 1rem 0;
  font-size: 1.2rem;
  color: #333;
  font-weight: 600;
  line-height: 1.4;
}

.task-meta {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.task-category, .task-priority {
  font-size: 0.8rem;
  font-weight: 600;
  padding: 4px 12px;
  border-radius: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.task-category.work {
  background: rgba(33, 150, 243, 0.2);
  color: #2196F3;
}

.task-category.personal {
  background: rgba(76, 175, 80, 0.2);
  color: #4CAF50;
}

.task-category.family {
  background: rgba(255, 152, 0, 0.2);
  color: #FF9800;
}

.task-category.important {
  background: rgba(244, 67, 54, 0.2);
  color: #F44336;
}

.task-priority.priority-HIGH {
  background: rgba(244, 67, 54, 0.2);
  color: #F44336;
}

.task-priority.priority-MEDIUM {
  background: rgba(255, 193, 7, 0.2);
  color: #FFC107;
}

.task-priority.priority-LOW {
  background: rgba(76, 175, 80, 0.2);
  color: #4CAF50;
}

/* 周视图 */
.week-view h2, .month-view h2 {
  margin: 0 0 1rem 0;
  font-size: 1.3rem;
  color: #333;
  font-weight: 600;
}

.week-header, .month-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.week-grid {
  height: calc(100vh - 250px);
  overflow: auto;
  position: relative;
}

/* 表格布局 */
.calendar-table {
  display: flex;
  flex-direction: column;
  border: none;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.12);
  background: white;
  width: 100%;
  min-width: 800px;
}

/* 表头 */
.table-header {
  display: grid;
  grid-template-columns: 80px repeat(7, 1fr);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
  width: 100%;
  flex-shrink: 0;
  box-sizing: border-box;
}

.time-header-cell {
  background: rgba(255, 255, 255, 0.1);
  border-right: 1px solid rgba(255, 255, 255, 0.2);
  padding: 16px 0;
  text-align: center;
}

.date-header-cell {
  padding: 16px 12px;
  text-align: center;
  border-right: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
  box-sizing: border-box;
}

.date-header-cell:last-child {
  border-right: none;
}

.date-header-cell:hover {
  background: rgba(255, 255, 255, 0.1);
}

.day-name {
  font-size: 0.9rem;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 6px;
  font-weight: 600;
}

.day-date {
  font-size: 1.2rem;
  font-weight: 700;
  color: white;
}

.day-date.today {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto;
  font-size: 1.1rem;
  box-shadow: 0 4px 12px rgba(255, 255, 255, 0.3);
}

/* 表格内容 */
.table-body {
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
}

/* 行 */
.table-row {
  display: grid;
  grid-template-columns: 80px repeat(7, 1fr);
  border-bottom: 1px solid rgba(102, 126, 234, 0.1);
  transition: all 0.2s ease;
  box-sizing: border-box;
}

.table-row:hover {
  background: rgba(102, 126, 234, 0.02);
}

.table-row:last-child {
  border-bottom: none;
}

/* 时间单元格 */
.time-cell {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(102, 126, 234, 0.02) 100%);
  border-right: 1px solid rgba(102, 126, 234, 0.1);
  padding: 6px 8px;
  font-size: 0.8rem;
  color: #667eea;
  text-align: right;
  font-weight: 600;
  box-sizing: border-box;
  position: relative;
  line-height: 1;
  width: auto;
}

.time-cell::after {
  content: '';
  position: absolute;
  right: 0;
  top: 0;
  height: 100%;
  width: 1px;
  background: linear-gradient(to bottom, transparent, rgba(102, 126, 234, 0.3), transparent);
}

/* 事件单元格 */
.event-cell {
  border: none;
  padding: 8px;
  position: relative;
  min-height: 50px;
  background: white;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: none;
  border-radius: 8px;
  margin: 2px;
  box-sizing: border-box;
}

.event-cell:last-child {
  border: none;
}

.event-cell:hover {
  background: rgba(102, 126, 234, 0.08);
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.15);
  transform: translateY(-1px);
}

/* 事件卡片 */
.event-card {
  color: white;
  border-radius: 6px;
  padding: 6px 8px;
  margin-bottom: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.75rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  min-height: 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

/* 移除固定的背景渐变，使用内联样式设置的纯色背景 */
/* 分类颜色通过 getCategoryColor 方法动态设置 */

.event-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: rgba(255, 255, 255, 0.3);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.event-card:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.event-card:hover::before {
  opacity: 1;
}

.event-time {
  font-size: 0.7rem;
  opacity: 0.9;
  margin-bottom: 2px;
  font-weight: 600;
  letter-spacing: 0.3px;
  line-height: 1;
}

.event-title {
  font-weight: 600;
  font-size: 0.75rem;
  line-height: 1.2;
  margin-bottom: 2px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

.event-status {
  font-size: 0.65rem;
  font-weight: 600;
  padding: 2px 6px;
  border-radius: 8px;
  display: inline-block;
  text-transform: uppercase;
  letter-spacing: 0.3px;
  background: rgba(255, 255, 255, 0.2);
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  line-height: 1;
}

.event-status:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.event-status.status-pending {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.event-status.status-completed {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

/* 月视图 */
.month-view-grid {
  width: 100%;
  display: flex;
  flex-direction: column;
  height: calc(100vh - 300px);
  overflow: hidden;
  padding: 0;
  margin: 0;
}

/* 星期标题和日期网格使用完全相同的网格设置 */
.month-weekdays,
.month-days-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 1px;
  background: #e0e0e0;
  box-sizing: border-box;
  width: 100%;
  padding: 0;
  margin: 0;
}

/* 星期标题样式 */
.month-weekdays {
  margin-bottom: 0;
}

.month-weekday {
  padding: 1rem;
  text-align: center;
  background: white;
  font-weight: 600;
  color: #666;
  font-size: 0.85rem;
  box-sizing: border-box;
  min-height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0;
}

/* 日期网格样式 */
.month-days-grid {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  /* 解决滚动条导致的对齐问题 */
  scrollbar-width: thin;
  scrollbar-color: #667eea transparent;
}

/* 自定义滚动条样式 */
.month-days-grid::-webkit-scrollbar {
  width: 8px;
}

.month-days-grid::-webkit-scrollbar-track {
  background: transparent;
}

.month-days-grid::-webkit-scrollbar-thumb {
  background: #667eea;
  border-radius: 4px;
}

.month-days-grid::-webkit-scrollbar-thumb:hover {
  background: #5a6fd8;
}

.month-day {
  background: white;
  min-height: 120px;
  padding: 0.75rem;
  display: flex;
  flex-direction: column;
  position: relative;
  box-sizing: border-box;
  margin: 0;
}

.month-day.other-month {
  background: #f8f9fa;
}

.month-day.today .month-day-number {
  background: #667eea;
  color: white;
  border-radius: 50%;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
}

.month-day-number {
  font-size: 0.9rem;
  color: #333;
  margin-bottom: 0.5rem;
  font-weight: 500;
}

.month-day-events {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
  overflow: hidden;
}

.event-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.2s ease;
}

.event-dot:hover {
  transform: scale(1.5);
}

.event-dot.work {
  background: #2196F3;
}

.event-dot.personal {
  background: #4CAF50;
}

.event-dot.family {
  background: #FF9800;
}

.event-dot.important {
  background: #F44336;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(5px);
}

.modal-content {
  background: white;
  border-radius: 16px;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.2);
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  animation: modalSlideIn 0.3s ease;
}

@keyframes modalSlideIn {
  from {
    opacity: 0;
    transform: translateY(-50px) scale(0.9);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #e0e0e0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  border-radius: 16px 16px 0 0;
}

.modal-header h2 {
  margin: 0;
  font-size: 1.3rem;
  color: #333;
  font-weight: 600;
}

.btn-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #666;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.btn-close:hover {
  background: rgba(0, 0, 0, 0.1);
}

/* 表单样式 */
.task-form {
  padding: 1.5rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-row {
  display: flex;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.form-row .form-group {
  flex: 1;
  margin-bottom: 0;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 600;
  color: #333;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
  font-family: inherit;
  transition: all 0.3s ease;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1);
}

.required {
  color: #dc3545;
}

.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  margin-top: 2rem;
  padding-top: 1.5rem;
  border-top: 1px solid #e0e0e0;
}

/* 任务详情弹窗样式 */
.task-detail-modal {
  max-width: 500px;
  width: 90%;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.98) 0%, rgba(247, 243, 255, 0.98) 100%);
  border-radius: 16px;
  box-shadow: 0 12px 32px rgba(123, 67, 151, 0.2);
  border: 1px solid rgba(139, 92, 246, 0.1);
  backdrop-filter: blur(20px);
  overflow: hidden;
}

.modal-title {
  margin: 0;
  font-size: 1.2rem;
  font-weight: 700;
  color: #374151;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.task-detail-content {
  padding: 1.25rem 1.5rem;
}

.detail-section {
  margin-bottom: 1rem;
}

.detail-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
  margin-bottom: 1rem;
}

.detail-label {
  font-size: 0.8rem;
  font-weight: 600;
  color: #6b7280;
  margin-bottom: 0.375rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  display: flex;
  align-items: center;
  gap: 0.375rem;
}

.detail-label::before {
  content: '';
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: #667eea;
  display: inline-block;
}

.detail-value {
  font-size: 0.95rem;
  font-weight: 500;
  color: #374151;
  line-height: 1.4;
}

.detail-title {
  font-size: 1.1rem;
  font-weight: 700;
  color: #1f2937;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  padding: 0.25rem 0;
  margin-bottom: 0.25rem;
}

.detail-description {
  background: rgba(102, 126, 234, 0.05);
  padding: 0.875rem;
  border-radius: 8px;
  border-left: 3px solid #667eea;
  white-space: pre-wrap;
  font-size: 0.9rem;
  line-height: 1.5;
  color: #4b5563;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.08);
  max-height: 120px;
  overflow-y: auto;
}

/* 优先级徽章样式 */
.priority-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 16px;
  font-size: 0.8rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  transition: all 0.3s ease;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
}

.priority-badge.priority-HIGH {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.15) 0%, rgba(239, 68, 68, 0.08) 100%);
  color: #dc2626;
  border: 1px solid rgba(239, 68, 68, 0.3);
}

.priority-badge.priority-MEDIUM {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.15) 0%, rgba(245, 158, 11, 0.08) 100%);
  color: #d97706;
  border: 1px solid rgba(245, 158, 11, 0.3);
}

.priority-badge.priority-LOW {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.15) 0%, rgba(16, 185, 129, 0.08) 100%);
  color: #059669;
  border: 1px solid rgba(16, 185, 129, 0.3);
}

/* 状态徽章样式 */
.status-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 16px;
  font-size: 0.8rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  transition: all 0.3s ease;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
}

.status-badge.status-pending {
  background: linear-gradient(135deg, rgba(255, 193, 7, 0.15) 0%, rgba(255, 193, 7, 0.08) 100%);
  color: #d97706;
  border: 1px solid rgba(255, 193, 7, 0.3);
}

.status-badge.status-completed {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.15) 0%, rgba(16, 185, 129, 0.08) 100%);
  color: #059669;
  border: 1px solid rgba(16, 185, 129, 0.3);
}

/* 分类徽章样式 */
.category-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 16px;
  font-size: 0.8rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border: 1px solid transparent;
  transition: all 0.3s ease;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
}

.category-badge.work {
  background: linear-gradient(135deg, rgba(33, 150, 243, 0.15) 0%, rgba(33, 150, 243, 0.08) 100%);
  color: #1d4ed8;
  border-color: rgba(33, 150, 243, 0.3);
}

.category-badge.personal {
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.15) 0%, rgba(76, 175, 80, 0.08) 100%);
  color: #059669;
  border-color: rgba(76, 175, 80, 0.3);
}

.category-badge.family {
  background: linear-gradient(135deg, rgba(255, 152, 0, 0.15) 0%, rgba(255, 152, 0, 0.08) 100%);
  color: #d97706;
  border-color: rgba(255, 152, 0, 0.3);
}

.category-badge.important {
  background: linear-gradient(135deg, rgba(244, 67, 54, 0.15) 0%, rgba(244, 67, 54, 0.08) 100%);
  color: #dc2626;
  border-color: rgba(244, 67, 54, 0.3);
}

.detail-actions {
  display: flex;
  gap: 0.75rem;
  justify-content: flex-end;
  padding: 0.75rem 1.5rem;
  border-top: 1px solid rgba(102, 126, 234, 0.1);
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(102, 126, 234, 0.02) 100%);
  border-radius: 0 0 16px 16px;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: rgba(102, 126, 234, 0.1);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: rgba(102, 126, 234, 0.3);
  border-radius: 4px;
  transition: all 0.3s ease;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(102, 126, 234, 0.5);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .task-main {
    flex-direction: column;
  }
  
  .task-sidebar {
    width: 100%;
    flex-direction: row;
    flex-wrap: wrap;
  }
  
  .sidebar-section {
    flex: 1;
    min-width: 250px;
  }
}

@media (max-width: 768px) {
  .task-header {
    flex-direction: column;
    gap: 1rem;
    padding: 1rem;
  }
  
  .header-right {
    width: 100%;
    justify-content: center;
  }
  
  .task-main {
    padding: 1rem;
  }
  
  .task-content {
    padding: 1rem;
  }
  
  .form-row {
    flex-direction: column;
    gap: 1rem;
  }
  
  .detail-row {
    grid-template-columns: 1fr;
  }
  
  .view-switcher {
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .btn {
    margin: 5px;
  }
}
</style>

