# ZIP 文件打包函数文档

## 概述

本 Markdown 文件文档化了一个 JavaScript 函数 `createAndDownloadZip`，用于在浏览器环境中根据文件列表按文件夹分组，下载文件内容，并生成多层 ZIP 档案。该函数依赖 `JSZip` 库，适用于 Vue.js 或其他前端框架。

### 功能描述
- **输入**：文件列表（数组）和总 ZIP 文件名。
- **过程**：
  1. 按 `folderName` 分组文件。
  2. 为每个文件夹下载文件并创建子 ZIP。
  3. 将子 ZIP 打包成总 ZIP（带压缩）。
  4. 自动下载总 ZIP。
- **错误处理**：统计下载成功/失败文件，部分失败不中断流程。
- **依赖**：
  - `JSZip`：用于 ZIP 操作。
  - 外部函数：`downloadFileAsBlob(url)`（下载文件为 Blob）和 `downloadBlob(blob, filename)`（触发下载）。

## 函数签名

```javascript
async function createAndDownloadZip(files, zipFileName) {
  // 函数体...
}
```

### 参数
| 参数       | 类型    | 描述                                                                 | 示例值 |
|------------|---------|----------------------------------------------------------------------|--------|
| `files`   | Array   | 文件对象数组，每个对象包含 `folderName`（文件夹名）、`name`（文件名）和 `url`（下载 URL）。 | `[{ folderName: 'docs', name: 'file1.txt', url: 'https://example.com/file1.txt' }]` |
| `zipFileName` | String | 总 ZIP 文件的下载文件名（包含 `.zip` 扩展）。                        | `'my-archive.zip'` |

### 返回值
- 无显式返回值（异步函数）。
- 通过 `console.log` 输出日志。
- 成功时触发浏览器下载总 ZIP 文件。

## 详细实现

### 1. 初始化和分组
```javascript
let successCount = 0;
let failCount = 0;

// 按 folderName 分组
const groups = files.reduce((acc, file) => {
  if (!acc[file.folderName]) {
    acc[file.folderName] = [];
  }
  acc[file.folderName].push({ ...file });
  return acc;
}, {});
console.log('groups-------------------------', groups);
```
- 使用 `reduce` 创建分组对象：`{ 'folder1': [file1, file2], 'folder2': [...] }`。
- 浅拷贝文件对象以避免修改原数据。

### 2. 创建子 ZIP
```javascript
const subZips = {};
for (const [foldername, files] of Object.entries(groups)) {
  console.log('foldername', foldername);
  console.log('files', files);
  const zip = new JSZip();
  for (const item of files) {
    try {
      const fileData = await downloadFileAsBlob(item.url);
      zip.file(item.name, fileData);
      successCount++;
    } catch (error) {
      console.error('下载失败:', item.name, error);
      failCount++;
    }
  }
  subZips[foldername] = await zip.generateAsync({ type: 'blob' });
}
console.log('subZips', subZips);
```
- 串行下载每个文件（可优化为并行）。
- 子 ZIP 无压缩，包含该文件夹所有成功文件（路径为 `item.name`）。

### 3. 错误检查
```javascript
if (successCount === 0) {
  console.log('所有文件下载失败');
  return;
}

if (failCount > 0) {
  console.log(`${failCount} 个文件下载失败，将打包其余 ${successCount} 个文件`);
}
```
- 全失败：提前返回。
- 部分失败：日志警告，继续打包。

### 4. 创建总 ZIP 和下载
```javascript
const totalZip = new JSZip();
for (const [foldername, blob] of Object.entries(subZips)) {
  totalZip.file(`${foldername}.zip`, blob);
}
const totalBlob = await totalZip.generateAsync({
  type: 'blob',
  compression: 'DEFLATE',
  compressionOptions: { level: 6 }
});
downloadBlob(totalBlob, zipFileName);
console.log(`成功打包 ${successCount} 个文件`);
```
- 总 ZIP 结构：直接包含子 ZIP 文件（如 `folder1.zip`）。
- 启用 DEFLATE 压缩（级别 6：平衡速度与大小）。

## 使用示例

### 调用代码
```javascript
// 示例文件列表
const files = [
  { folderName: 'documents', name: 'report.pdf', url: 'https://example.com/report.pdf' },
  { folderName: 'documents', name: 'notes.txt', url: 'https://example.com/notes.txt' },
  { folderName: 'images', name: 'photo.jpg', url: 'https://example.com/photo.jpg' }
];

// 调用函数
createAndDownloadZip(files, 'project-archive.zip');
```

### 预期输出
- 控制台日志：分组信息、下载进度、成功统计。
- 下载文件：`project-archive.zip`，解压后得到 `documents.zip` 和 `images.zip`。

## 注意事项和优化建议

### 潜在问题
- **性能**：大文件或多文件时，串行下载慢。建议使用 `Promise.all` 并行下载：
  ```javascript
  const filePromises = files.map(item => 
    downloadFileAsBlob(item.url).then(data => ({ ...item, data })).catch(() => null)
  );
  const results = await Promise.all(filePromises);
  // 过滤 null 并计数
  ```
- **CORS**：文件 URL 需支持跨域（CORS）。
- **浏览器限制**：Blob 大小受内存限制；大档案可能失败。
- **空文件夹**：如果组为空，子 ZIP 为空 Blob。

### 扩展
- **进度条**：监听 `generateAsync` 的 `onUpdate` 事件显示进度。
- **文件夹结构**：在子 ZIP 中使用 `zip.folder(foldername)` 创建嵌套。
- **UI 集成**：在 Vue 中添加加载状态（`this.status = '下载中...'`）。
- **测试**：使用 Mock URL 测试下载函数。

### 依赖安装
```bash
npm install jszip
# 可选：file-saver 用于 downloadBlob
npm install file-saver
```

---

**文档版本**：1.0  
**更新日期**：2025-09-27  
