package org.jeecg.modules.service.impl;

import com.spire.pdf.FileFormat;
import com.spire.pdf.PdfCompressionLevel;
import com.spire.pdf.PdfDocument;
import com.spire.pdf.PdfPageBase;
import com.spire.pdf.exporting.PdfImageInfo;
import com.spire.pdf.graphics.PdfBitmap;
import com.spire.pdf.widget.PdfPageCollection;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.service.FileCompress;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * PDF 压缩文件
 * @author 13603
 */
@Component("pdf")
@Slf4j
public class PdfCompress implements FileCompress {
    @Override
    public void compress(File source, File target) {
        this.compress(source.getPath(),target.getPath());
    }

    @Override
    public void compress(String sourcePath, String targetPath) {
        log.info("PDF文件开始压缩");
        PdfDocument document = new PdfDocument(sourcePath);
        PdfPageCollection pages = document.getPages();
        //添加一个空白页，目的为了删除jar包添加的水印，后面再移除这一页
        PdfPageBase addPage = pages.add();
        // 总页数
        int count = pages.getCount();
        //禁用incremental update
        document.getFileInfo().setIncrementalUpdate(false);
        //设置PDF文档的压缩级别
        document.setCompressionLevel(PdfCompressionLevel.Best);

        //遍历文档中的页
        for (int i = 0; i <count; i++) {
            //获取指定页
            PdfPageBase page = pages.get(i);
            PdfImageInfo[] images = page.getImagesInfo();
            if (images != null && images.length > 0){
                for (int j = 0; j < images.length; j++) {
                    PdfImageInfo image = images[j];
                    // 压缩高质量图片(这个本身是如果是高质量图片 会执行压缩 有压缩返回true 否在返回false)
                    // 所以这个当作图片质量的判断
                    boolean b = page.tryCompressImage(image.getIndex());
                    // 如果是高质量图片 执行压缩（因为如果是低质量图片被压缩 会变得模糊）
                    if (b){
                        PdfBitmap bp = new PdfBitmap(image.getImage());
                        // 设置质量 0-100 越小压缩 越大
                        bp.setQuality(100);
                        page.replaceImage(j, bp);
                    }
                }
            }
        }
        //移除添加的哪一页
        pages.remove(addPage);
        //保存并关闭文档
        document.saveToFile(targetPath, FileFormat.PDF);
        document.close();
    }
}
