<template>
  <router-view />
</template>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body {
  font-family: 'DM Sans', -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Microsoft YaHei', sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}
#app { min-height: 100vh; background: linear-gradient(135deg, #F8FAFC 0%, #F1F5F9 100%); }

h1, h2, h3, h4 { font-family: 'Space Grotesk', 'DM Sans', sans-serif; }

.el-button--primary {
  background: linear-gradient(135deg, #6366F1, #8B5CF6) !important;
  border: none !important;
  border-radius: 10px !important;
  font-weight: 500;
  transition: all 0.2s;
  box-shadow: 0 4px 14px rgba(99,102,241,0.2);
}
.el-button--primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 24px rgba(99,102,241,0.3);
}

.el-card {
  border-radius: 14px !important;
  background: rgba(255,255,255,0.8) !important;
  backdrop-filter: blur(16px) !important;
  -webkit-backdrop-filter: blur(16px) !important;
  border: 1px solid rgba(0,0,0,0.06) !important;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04) !important;
}

.el-input .el-input__wrapper {
  border-radius: 10px !important;
  background: #fff !important;
  border: 1px solid #E2E8F0 !important;
  box-shadow: 0 1px 2px rgba(0,0,0,0.03) !important;
  transition: all 0.2s;
}
.el-input .el-input__wrapper:hover { border-color: #CBD5E1 !important; }
.el-input .el-input__wrapper.is-focus {
  border-color: #6366F1 !important;
  box-shadow: 0 0 0 3px rgba(99,102,241,0.12) !important;
}

.el-menu--horizontal { border-bottom: none !important; }
.el-tag { border-radius: 6px !important; }
.el-dialog { border-radius: 16px !important; }
.el-breadcrumb__inner { font-weight: 500; }

.el-table {
  border-radius: 14px; overflow: hidden;
  --el-table-border-color: #F1F5F9;
  --el-table-header-bg-color: #F8FAFC;
  --el-table-row-hover-bg-color: #EEF2FF;
}
</style>
