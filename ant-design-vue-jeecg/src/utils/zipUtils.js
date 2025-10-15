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
  let successCount = 0
  let failCount = 0

  // 按 foldername 分组
  const groups = files.reduce((acc, file) => {
    if (!acc[file.folderName]) {
      acc[file.folderName] = []
    }
    acc[file.folderName].push({
      ...file
    })
    return acc
  }, {})
  console.log('groups-------------------------', groups)
  // 创建每个子 ZIP
  const subZips = {}
  for (const [foldername, files] of Object.entries(groups)) {
    console.log('foldername', foldername)
    console.log('files', files)
    const zip = new JSZip()
    // for (const item of files) {
    //   try {
    //     const fileData = await downloadFileAsBlob(item.url)
    //     console.log('item.name',item.name)
    //     zip.file(item.name, fileData)
    //     successCount++
    //   } catch (error) {
    //     console.error('下载失败:', item.name, error)
    //     failCount++
    //   }
    // }

    const filePromises = files.map(item =>
      downloadFileAsBlob(item.url)
        .then(blob => ({ ...item, blob }))
        .catch(() => null)
    )
    console.log('filePromises', filePromises)
    // 并行下载
    const results = await Promise.all(filePromises)
    if (results && results.length > 0) {
      results.forEach(item => {
        if (item.blob) {
          zip.file(item.name, item.blob)
          successCount++
        } else {
          failCount++
        }
      })
    }
    console.log('results', results)
    subZips[foldername] = await zip.generateAsync({ type: 'blob' })
  }
  console.log('subZips', subZips)

  if (successCount === 0) {
    console.log('所有文件下载失败')
    return
  }

  if (failCount > 0) {
    console.log(`${failCount} 个文件下载失败，将打包其余 ${successCount} 个文件`)
  }
  // 创建总 ZIP
  const totalZip = new JSZip()
  for (const [foldername, blob] of Object.entries(subZips)) {
    totalZip.file(`${foldername}.zip`, blob)
  }
  const totalBlob = await totalZip.generateAsync(
    // { type: 'blob' }
    {
      type: 'blob',
      compression: 'DEFLATE',
      compressionOptions: { level: 6 }
    }
  )
  downloadBlob(totalBlob, zipFileName)
  console.log(`成功打包 ${successCount} 个文件`)
}

async function createAndDownloadZip2(files, zipFileName) {
  let successCount = 0
  let failCount = 0

  // 按 foldername 分组
  // const groups = files.reduce((acc, file) => {
  //   if (!acc[file.folderName]) {
  //     acc[file.folderName] = []
  //   }
  //   acc[file.folderName].push({
  //     ...file
  //   })
  //   return acc
  // }, {})
  // console.log('groups-------------------------', groups)
  // // 创建每个子 ZIP
  // const subZips = {}
  // for (const [foldername, files] of Object.entries(groups)) {
  //   console.log('foldername', foldername)
  //   console.log('files', files)

  // }
  const zip = new JSZip()
  const filePromises = files.map(item =>
    downloadFileAsBlob(item.url)
      .then(blob => ({ ...item, blob }))
      .catch(() => null)
  )
  console.log('filePromises', filePromises)
  // 并行下载
  const results = await Promise.all(filePromises)
  if (results && results.length > 0) {
    results.forEach(item => {
      if (item.blob) {
        zip.file(item.name, item.blob)
        successCount++
      } else {
        failCount++
      }
    })
  }
  console.log('results', results)
  const totalBlob = await zip.generateAsync({ type: 'blob' })
  // console.log('subZips', subZips)

  if (successCount === 0) {
    console.log('所有文件下载失败')
    return
  }

  if (failCount > 0) {
    console.log(`${failCount} 个文件下载失败，将打包其余 ${successCount} 个文件`)
  }
  // // 创建总 ZIP
  // const totalZip = new JSZip()
  // for (const [foldername, blob] of Object.entries(subZips)) {
  //   totalZip.file(`${foldername}.zip`, blob)
  // }
  // const totalBlob = await totalZip.generateAsync(
  //   // { type: 'blob' }
  //   {
  //     type: 'blob',
  //     compression: 'DEFLATE',
  //     compressionOptions: { level: 6 }
  //   }
  // )
  downloadBlob(totalBlob, zipFileName)
  console.log(`成功打包 ${successCount} 个文件`)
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
          const folderName = szh + '-' + title || '文件'

          // `${folderName}/图纸预览_${getFileName(arr[1])}`  --- 加 / 的话会创建文件夹

          if (tuzFile) {
            const arr = tuzFile.split(',')
            if (arr[0]) {
              fileList.push({
                url: getImgView(arr[0].trim()),
                // name: `${folderName}/图纸_${getFileName(arr[0])}`
                name: `${getFileName(arr[0])}`,
                folderName
              })
            }
            if (arr[1]) {
              fileList.push({
                url: getImgView(arr[1].trim()),
                // name: `${folderName}/图纸预览_${getFileName(arr[1])}`
                name: `${getFileName(arr[1])}`,
                folderName
              })
            }
          }
          if (files) {
            const threeD = files.split(',')
            if (threeD[0]) {
              fileList.push({
                url: getImgView(threeD[0].trim()),
                // name: `${folderName}/三维_${getFileName(threeD[0])}`
                name: `${getFileName(threeD[0])}`,
                folderName
              })
            }
          }
        })
        if (fileList.length === 0) {
          //   this.$message.warning('没有可打包的文件')
          console.log('没有可打包的文件')
          return
        }
        console.log('fileList', fileList)
        await createAndDownloadZip(fileList, `${`批量下载`}.zip`)
        resolve()
        return
      } else if (fileName === 'stp' || fileName === 'pdf') {
        //   const { tuzFile, files, title, szh } = this.model
        const fileList = []
        console.log('list', list)
        list.forEach(item => {
          const { tuzFile, files, title, szh } = item
          const folderName = szh + '-' + title || '文件'
          if (fileName === 'pdf') {
            // 二维图纸pdf
            if (tuzFile) {
              const arr = tuzFile.split(',')
              if (arr[0]) {
                fileList.push({
                  url: getImgView(arr[0].trim()),
                  name: `${getFileName(arr[0])}`,
                  folderName
                })
              }
              // 图片
              // if (arr[1]) {
              //   fileList.push({
              //     url: getImgView(arr[1].trim()),
              //     name: `${getFileName(arr[1])}`,
              //     folderName
              //   })
              // }
            }
          }
          if (fileName === 'stp') {
            if (files) {
              const threeD = files.split(',')
              if (threeD[0]) {
                fileList.push({
                  url: getImgView(threeD[0].trim()),
                  // name: `${folderName}/三维_${getFileName(threeD[0])}`
                  name: `${getFileName(threeD[0])}`,
                  folderName
                })
              }
            }
          }
        })
        if (fileList.length === 0) {
          //   this.$message.warning('没有可打包的文件')
          console.log('没有可打包的文件')
          return
        }
        console.log('fileList', fileList)
        await createAndDownloadZip2(fileList, `${`批量下载${fileName}`}.zip`)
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
