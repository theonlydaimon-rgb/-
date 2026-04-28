package com.controller;

import com.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.ConfigEntity;
import com.entity.EIException;
import com.service.ConfigService;
import com.utils.R;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ResourceUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Date;

/**
 * 文件上传下载控制器
 */
@RestController
@RequestMapping("file")
@SuppressWarnings({"unchecked", "rawtypes"})
public class FileController {

    @Autowired
    private ConfigService configService;

    /**
     * 上传文件
     */
    @RequestMapping("/upload")
    public R upload(@RequestParam("file") MultipartFile file, String type) throws Exception {
        if (file.isEmpty()) {
            throw new EIException("上传文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        String fileExt = "";
        if (originalName != null && originalName.lastIndexOf(".") >= 0) {
            fileExt = originalName.substring(originalName.lastIndexOf(".") + 1);
        }
        if (StringUtils.isBlank(fileExt)) {
            fileExt = "dat";
        }

        File runtimeUploadDir = resolveRuntimeUploadDir();
        ensureDir(runtimeUploadDir);
        File sourceUploadDir = resolveSourceUploadDir();
        ensureDir(sourceUploadDir);

        String fileName = new Date().getTime() + "." + fileExt;
        File runtimeDest = new File(runtimeUploadDir, fileName);
        file.transferTo(runtimeDest);

        // 同步保存到项目静态目录，避免重启后丢失
        File sourceDest = new File(sourceUploadDir, fileName);
        if (!runtimeDest.getCanonicalPath().equals(sourceDest.getCanonicalPath())) {
            FileUtils.copyFile(runtimeDest, sourceDest);
        }

        if (StringUtils.isNotBlank(type) && "1".equals(type)) {
            ConfigEntity configEntity = configService.selectOne(new EntityWrapper<ConfigEntity>().eq("name", "faceFile"));
            if (configEntity == null) {
                configEntity = new ConfigEntity();
                configEntity.setName("faceFile");
            }
            configEntity.setValue(fileName);
            configService.insertOrUpdate(configEntity);
        }
        return R.ok().put("file", fileName);
    }

    /**
     * 下载文件
     */
    @IgnoreAuth
    @RequestMapping("/download")
    public ResponseEntity<byte[]> download(@RequestParam String fileName) {
        try {
            File file = findExistingUploadFile(fileName);
            if (file != null && file.exists() && file.isFile()) {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                headers.setContentDispositionFormData("attachment", fileName);
                return new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.CREATED);
            }
            return new ResponseEntity<byte[]>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new ResponseEntity<byte[]>(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private File findExistingUploadFile(String fileName) throws IOException {
        if (StringUtils.isBlank(fileName)) {
            return null;
        }
        File runtimeFile = new File(resolveRuntimeUploadDir(), fileName);
        if (runtimeFile.exists() && runtimeFile.isFile()) {
            return runtimeFile;
        }
        File sourceFile = new File(resolveSourceUploadDir(), fileName);
        if (sourceFile.exists() && sourceFile.isFile()) {
            return sourceFile;
        }
        return null;
    }

    private File resolveRuntimeUploadDir() throws IOException {
        File classpathStaticRoot = new File(ResourceUtils.getURL("classpath:static").getPath());
        return new File(classpathStaticRoot, "upload");
    }

    private File resolveSourceUploadDir() {
        return new File("src/main/resources/static/upload");
    }

    private void ensureDir(File dir) {
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}

