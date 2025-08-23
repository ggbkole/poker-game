const axios = require('axios');
const path = require('path');

const fileNames = '00-df-jjzj-01_jig.stp,00-df-jjzj-02_jig.stp,00-df-jjzj-07_jig.stp,00-df-jjzj-12_jig.stp,00-df-jjzj-15_jig.stp,00-zft-dcsl-005_jig_prt.stp,00-zft-dcsl-048_jig_prt.stp,00-zft-dcsl-049_jig_prt.stp,00-zft-dcsl-050_jig_prt.stp,00-zft-dcsl-059_jig_prt.stp,00-zft-dcsl-060_jig_prt.stp,00-zmg-mmi-033_jig.stp,01-1424aacq-001_jig.stp'.split(',');

console.log(fileNames);

const processFiles = async () => {
    const promises = fileNames.map(item => {
        return axios.get('http://192.168.12.5:8000/getStpData', {
            params: {
                path: path.join('C:\\Users\\test03\\Desktop\\stp\\', item)
            }
        }).then(response => {
            console.log(`处理文件 ${item} 成功:`, response.data);
            return { file: item, success: true, data: response.data };
        }).catch(error => {
            console.error(`处理文件 ${item} 失败:`, error.message);
            return { file: item, success: false, error: error.message };
        });
    });

    try {
        const results = await Promise.all(promises);
        console.log('所有文件处理完成:', results);
    } catch (error) {
        console.error('批量处理失败:', error);
    }
};

processFiles();