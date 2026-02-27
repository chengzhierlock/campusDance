## npm 依赖安装执行计划

### 环境状态
- ✅ package.json 已存在且配置完整
- ❌ node_modules 目录不存在（需要安装）

### 执行步骤

#### 步骤 1: 设置镜像源
```bash
npm config set registry https://registry.npmmirror.com
```

#### 步骤 2: 首次安装尝试
```bash
npm install
```

#### 步骤 3: 自动修复策略（如遇错误）
- **ERESOLVE / peer dependency 冲突** → 自动执行 `npm install --legacy-peer-deps`
- **sass/node-sass 下载失败** → 自动执行 `npm install sass -D`
- **网络超时** → 自动重试最多 3 次

#### 步骤 4: 验证安装
```bash
npm list --depth=0
```

### 预期结果
- node_modules 目录生成
- 所有依赖正确安装
- 无致命错误

请确认后开始执行安装流程。