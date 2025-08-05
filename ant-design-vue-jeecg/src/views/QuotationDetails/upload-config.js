/**
 * 文件上传配置
 * 
 * 这个配置文件用于控制文件上传功能的行为
 * 开发者可以根据需要修改这些配置项
 */

// 支持的文件格式常量
export const SUPPORTED_FILE_TYPES = [
  '.zip',   // 压缩包格式
  '.pdf',   // PDF文档
  '.stp',   // STEP 3D模型文件
  '.step',  // STEP 3D模型文件（完整扩展名）
  '.prt',   // Pro/E零件文件
  // '.stl',   // STL 3D模型文件
  // '.dwg',   // AutoCAD图纸文件
  // '.dxf',   // AutoCAD交换文件
  // '.igs',   // IGES 3D模型文件
  // '.x_t'    // Parasolid 3D模型文件
]

// 3D文件格式常量
export const THREE_D_FILE_TYPES = [
  '.stp',     // STEP 3D模型文件
  '.step',    // STEP 3D模型文件（完整扩展名）
  '.prt',     // Pro/E零件文件
  // '.sldprt',  // SolidWorks零件文件
  // '.ipt',     // Inventor零件文件
  // '.par',     // Solid Edge零件文件
  // '.catpart', // CATIA零件文件
  // '.igs',     // IGES 3D模型文件
  // '.x_t',     // Parasolid 3D模型文件
  // '.stl'      // STL 3D模型文件
]

/**
 * 文件名比较配置
 * 
 * true:  区分大小写
 *        - Part1.stp 和 PART1.pdf 会被分别打包
 *        - 只有完全匹配的扩展名才被认为是有效的
 * 
 * false: 不区分大小写（推荐）
 *        - Part1.stp 和 PART1.pdf 会被分组到一起
 *        - .STP 和 .stp 被认为是相同的文件类型
 */
export const CASE_SENSITIVE = false

/**
 * 其他配置选项
 */
export const UPLOAD_CONFIG = {
  // 是否启用文件分组打包功能
  enableGrouping: true,

  // 是否显示详细的处理日志
  enableDebugLog: true,

  // 单个zip文件的最大大小（字节）
  maxZipSize: 100 * 1024 * 1024, // 100MB

  // 单次上传的最大文件数量
  maxFileCount: 50
}

/**
 * 获取支持的文件格式文本（用于显示）
 */
export function getSupportedFormatsText() {
  return SUPPORTED_FILE_TYPES.join(', ')
}

/**
 * 获取accept属性值（用于input元素）
 */
export function getAcceptFileTypes() {
  return SUPPORTED_FILE_TYPES.join(',')
}

/**
 * 检查文件类型是否有效
 * @param {string} fileName - 文件名
 * @returns {boolean} 是否为支持的文件类型
 */
export function isValidFileType(fileName) {
  const extension = getFileExtension(fileName)
  if (CASE_SENSITIVE) {
    return SUPPORTED_FILE_TYPES.includes(extension)
  } else {
    return SUPPORTED_FILE_TYPES.some(type =>
      type.toLowerCase() === extension.toLowerCase()
    )
  }
}

/**
 * 获取文件扩展名
 * @param {string} fileName - 文件名
 * @returns {string} 文件扩展名（包含点号）
 */
export function getFileExtension(fileName) {
  const lastDotIndex = fileName.lastIndexOf('.')
  return lastDotIndex !== -1 ? fileName.substring(lastDotIndex) : ''
}

/**
 * 获取文件名（不包含扩展名）
 * @param {string} fileName - 文件名
 * @returns {string} 不包含扩展名的文件名
 */
export function getFileNameWithoutExtension(fileName) {
  const lastDotIndex = fileName.lastIndexOf('.')
  return lastDotIndex !== -1 ? fileName.substring(0, lastDotIndex) : fileName
}

/**
 * 检查是否为zip文件
 * @param {string} fileName - 文件名
 * @returns {boolean} 是否为zip文件
 */
export function isZipFile(fileName) {
  const extension = getFileExtension(fileName)
  if (CASE_SENSITIVE) {
    return extension === '.zip'
  } else {
    return extension.toLowerCase() === '.zip'
  }
}

/**
 * 检查是否为PDF文件
 * @param {string} fileName - 文件名
 * @returns {boolean} 是否为PDF文件
 */
export function isPdfFile(fileName) {
  const extension = getFileExtension(fileName)
  if (CASE_SENSITIVE) {
    return extension === '.pdf'
  } else {
    return extension.toLowerCase() === '.pdf'
  }
}

/**
 * 检查是否为3D文件
 * @param {string} fileName - 文件名
 * @returns {boolean} 是否为3D文件
 */
export function is3DFile(fileName) {
  const extension = getFileExtension(fileName)
  if (CASE_SENSITIVE) {
    return THREE_D_FILE_TYPES.includes(extension)
  } else {
    return THREE_D_FILE_TYPES.some(type =>
      type.toLowerCase() === extension.toLowerCase()
    )
  }
}
