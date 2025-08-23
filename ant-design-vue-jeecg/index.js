const axios = require('axios');
const path = require('path');

const fileNames = '00-df-jjzj-01_jig.stp,00-df-jjzj-02_jig.stp,00-df-jjzj-07_jig.stp,00-df-jjzj-12_jig.stp,00-df-jjzj-15_jig.stp,00-zft-dcsl-005_jig_prt.stp,00-zft-dcsl-048_jig_prt.stp,00-zft-dcsl-049_jig_prt.stp,00-zft-dcsl-050_jig_prt.stp,00-zft-dcsl-059_jig_prt.stp,00-zft-dcsl-060_jig_prt.stp,00-zmg-mmi-033_jig.stp,01-1424aacq-001_jig.stp'.split(',');

console.log(fileNames);

const processFiles = () => {
    for (const item of fileNames) {
        try {
            const response = axios.get('http://192.168.12.5:8000/getStpData', {
                params: {
                    path: path.join('C:\\Users\\test03\\Desktop\\stp\\', item)
                }
            });
            console.log(`处理文件 ${item} 成功:`, response.data);
        } catch (error) {
            console.error(`处理文件 ${item} 失败:`, error.message);
        }
    }
};

processFiles();