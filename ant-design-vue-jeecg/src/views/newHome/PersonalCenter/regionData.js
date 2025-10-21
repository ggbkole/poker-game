import pcaData from './pca-code.json'

// 从 pca-code.json 读取数据并转换为所需格式
// pca-code.json 包含完整的省市区三级数据结构
export const provinces = pcaData.map(province => ({
  code: province.code,
  name: province.name,
  children: province.children.map(city => ({
    code: city.code,
    name: city.name,
    children: city.children || []
  }))
}))
