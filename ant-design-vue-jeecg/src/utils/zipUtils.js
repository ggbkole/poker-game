import { getFileAccessHttpUrl } from '@/api/manage'
import JSZip from 'jszip'

// downFile('', 'zip')
function getImgView(text) {
  if (text && text.indexOf(',') > 0) {
    text = text.substring(0, text.indexOf(','))
  }
  return getFileAccessHttpUrl(text)
}
async function downloadFileAsBlob(url) {
  const response = await fetch(url, { method: 'GET' })
  if (!response.ok) {
    throw new Error(`HTTP error! status: ${response.status}`)
  }
  return await response.blob()
}
function downloadBlob(blob, fileName) {
  const link = document.createElement('a')
  const objectUrl = window.URL.createObjectURL(blob)
  link.style.display = 'none'
  link.href = objectUrl
  link.setAttribute('download', fileName)
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(objectUrl)
}
async function createAndDownloadZip(files, zipFileName) {
  const zip = new JSZip()
  let successCount = 0
  let failCount = 0

  for (const file of files) {
    try {
      const fileData = await downloadFileAsBlob(file.url)
      zip.file(file.name, fileData)
      successCount++
    } catch (error) {
      console.error('下载失败:', file.name, error)
      failCount++
    }
  }

  if (successCount === 0) {
    // this.$message.error('所有文件下载失败')
    console.log('所有文件下载失败')
    return
  }

  if (failCount > 0) {
    // this.$message.warning(`${failCount} 个文件下载失败，将打包其余 ${successCount} 个文件`)
    console.log(`${failCount} 个文件下载失败，将打包其余 ${successCount} 个文件`)
  }

  const zipBlob = await zip.generateAsync({
    type: 'blob',
    compression: 'DEFLATE',
    compressionOptions: { level: 6 }
  })

  downloadBlob(zipBlob, zipFileName)
  console.log(`成功打包 ${successCount} 个文件`)
  //   this.$message.success(`成功打包 ${successCount} 个文件`)
}

export function getFileName(path) {
  if (!path) return ''
  const p = path.split('?')[0]
  const idx = p.lastIndexOf('/')
  return idx >= 0 ? p.substring(idx + 1) : p
}
export function downAllFiles(list, fileName = 'zip') {
  //   console.log('downFile', this.model)
  // this.model.tuzFile =
  //   '1962840754215919618/SDJ-DEBUG-UHL-010_JIG----25.pdf,1962840754215919618/SDJ-DEBUG-UHL-010_JIG----25_1.png' // 2d
  // this.model.files =
  //   '1962840754215919618/sdj-debug-uhl-010_jig.stp,1962840754215919618/sdj-debug-uhl-010_jig.stl,1962840754215919618/sdj-debug-uhl-010_jig.jpg' // 3d

  return new Promise(async (resolve, reject) => {
    try {
      if (fileName === 'zip') {
        //   const { tuzFile, files, title, szh } = this.model
        const fileList = []
        console.log('list', list)
        list.forEach(item => {
          const { tuzFile, files, title, szh } = item
          const folderName = szh + ' - ' + title || '文件'
          if (tuzFile) {
            const arr = tuzFile.split(',')
            if (arr[0]) {
              fileList.push({
                url: getImgView(arr[0].trim()),
                // name: `${folderName}/图纸_${getFileName(arr[0])}`
                name: `${folderName}/${getFileName(arr[0])}`
              })
            }
            if (arr[1]) {
              fileList.push({
                url: getImgView(arr[1].trim()),
                // name: `${folderName}/图纸预览_${getFileName(arr[1])}`
                name: `${folderName}/${getFileName(arr[1])}`
              })
            }
          }
          if (files) {
            const threeD = files.split(',')
            if (threeD[0]) {
              fileList.push({
                url: getImgView(threeD[0].trim()),
                // name: `${folderName}/三维_${getFileName(threeD[0])}`
                name: `${folderName}/${getFileName(threeD[0])}`
              })
            }
          }
        })
        if (fileList.length === 0) {
          //   this.$message.warning('没有可打包的文件')
          console.log('没有可打包的文件')
          return
        }
        await createAndDownloadZip(fileList, `${`批量下载`}.zip`)
        resolve()
        return
      }
    } catch (e) {
      console.log(e)
      reject(e)
    }
  })

  //   if (type === 'tuzFile') {
  //     const url = tuzFile.split(',')
  //     if (fileName === 'pdf') {
  //       downloadFile(url[0], szh + ' - ' + title + '.' + fileName, null)
  //     } else if (fileName === 'png' && url[1]) {
  //       downloadFile(url[1], szh + ' - ' + title + '.' + fileName, null)
  //     } else {
  //     //   this.$message.warning('未找到对应文件')
  //       console.log('未找到对应文件')
  //     }
  //   } else {
  //     const arr = (files || '').split(',')
  //     if (arr[0]) {
  //       downloadFile(arr[0], szh + ' - ' + title + '.' + fileName, null)
  //     } else {
  //     //   this.$message.warning('未找到对应文件')
  //       console.log('未找到对应文件')
  //     }
  //   }
}
