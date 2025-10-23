export const showTooltip = (event, record) => {
  try {
    const obj = JSON.parse(record.sbJson)
    return obj.tuZhi
  } catch (error) {
    console.error('解析AI数据失败:', error)
  }
}

export const filterData = (item) => {
  if (item.tuzFile) {
    item.mc = item.tuzFile.split(',').filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
    item.twoDFile = item.tuzFile.split(',').filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
  }
  if (item.files) {
    item.threeDFileLst = item.files.split(',').filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
  }
  // console.log('item.sbJson', item.sbJson)
  if (item.sbJson) {
    const tuzhi = showTooltip(null, item)
    if (tuzhi && tuzhi.idCode) {
      item.idCode = tuzhi.idCode
    } else {
      item.idCode = ''
    }
  }
  return [item]
}

export const NumberToFixed = (value) => {
  if (isFinite(value)) {
    return value.toFixed(2)
  } else {
    return 0
  }
}
export const calculatePercentage = (totalPrice, itemPrice) => {
  if (typeof totalPrice !== 'number' || typeof itemPrice !== 'number' || totalPrice === 0) {
    return 0
  }
  const percentage = (itemPrice / totalPrice) * 100
  if (!isFinite(percentage)) {
    return 0
  }
  return Math.round(percentage * 100) / 100
}