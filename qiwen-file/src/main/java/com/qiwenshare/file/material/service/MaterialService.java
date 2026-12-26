package com.qiwenshare.file.material.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.domain.user.UserBean;
import com.qiwenshare.file.mapper.UserMapper;
import com.qiwenshare.file.material.domain.Comment;
import com.qiwenshare.file.material.domain.Course;
import com.qiwenshare.file.material.domain.DownloadRecord;
import com.qiwenshare.file.material.domain.Material;
import com.qiwenshare.file.material.domain.ThanksRecord;
import com.qiwenshare.file.material.dto.CommentDTO;
import com.qiwenshare.file.material.dto.MaterialUpdateDTO;
import com.qiwenshare.file.material.exception.BusinessException;
import com.qiwenshare.file.material.mapper.CommentMapper;
import com.qiwenshare.file.material.mapper.CourseMapper;
import com.qiwenshare.file.material.mapper.DownloadRecordMapper;
import com.qiwenshare.file.material.mapper.MaterialMapper;
import com.qiwenshare.file.material.mapper.ThanksRecordMapper;
import com.qiwenshare.file.material.vo.CommentVO;
import com.qiwenshare.file.material.vo.HotMaterialVO;
import com.qiwenshare.file.material.vo.MaterialDetailVO;
import com.qiwenshare.file.material.vo.MaterialListVO;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 传薪资料业务：上传、列表、详情、下载（防刷）、感谢、评论、我的上传。
 */
@Service
public class MaterialService extends ServiceImpl<MaterialMapper, Material> {

    private static final Set<String> BLOCKED_EXT = new HashSet<>(Arrays.asList(
            "exe", "bat", "cmd", "sh", "js", "jsp", "php", "dll", "msi", "com", "scr", "vbs", "jar", "war"));

    @Resource
    private MaterialMapper materialMapper;
    @Resource
    private CourseMapper courseMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private DownloadRecordMapper downloadRecordMapper;
    @Resource
    private ThanksRecordMapper thanksRecordMapper;
    @Resource
    private CommentMapper commentMapper;

    @Value("${chuanxin.upload-path:./data/material}")
    private String uploadPath;

    @Value("${chuanxin.max-file-size:209715200}")
    private long maxFileSize;

    public static String typeName(Integer type) {
        if (type == null) {
            return "其他";
        }
        switch (type) {
            case 1:
                return "笔记";
            case 2:
                return "真题";
            case 3:
                return "课件";
            case 4:
                return "经验贴";
            default:
                return "其他";
        }
    }

    // ---------------------------------------------------------------- 上传

    @Transactional(rollbackFor = Exception.class)
    public String upload(MultipartFile file, String title, Long courseId, Integer type,
                         String major, String grade, String description, String userId) {
        if (file == null || file.isEmpty()) {
            throw BusinessException.badRequest("请选择要上传的文件");
        }
        if (StringUtils.isBlank(title)) {
            throw BusinessException.badRequest("标题不能为空");
        }
        if (title.length() > 100) {
            throw BusinessException.badRequest("标题最多 100 字");
        }
        if (courseId == null || courseMapper.selectById(courseId) == null) {
            throw BusinessException.badRequest("请选择正确的课程");
        }
        if (type == null || type < 1 || type > 5) {
            type = 5;
        }
        if (file.getSize() > maxFileSize) {
            throw BusinessException.badRequest("文件超过大小限制");
        }
        String originalName = file.getOriginalFilename();
        if (StringUtils.isBlank(originalName)) {
            originalName = "file";
        }
        String extend = FilenameUtils.getExtension(originalName).toLowerCase();
        if (BLOCKED_EXT.contains(extend)) {
            throw BusinessException.badRequest("不允许上传该类型的文件");
        }

        String dateDir = new SimpleDateFormat("yyyy/MM").format(new Date());
        File dir = new File(uploadPath, dateDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BusinessException(500, "创建存储目录失败");
        }
        String storedName = UUID.randomUUID().toString().replace("-", "")
                + (extend.isEmpty() ? "" : "." + extend);
        File dest = new File(dir, storedName);
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BusinessException(500, "保存文件失败：" + e.getMessage());
        }

        Material material = new Material();
        material.setMaterialId(IdUtil.getSnowflakeNextIdStr());
        material.setTitle(title.trim());
        material.setCourseId(courseId);
        material.setType(type);
        material.setMajor(major);
        material.setGrade(grade);
        material.setDescription(description);
        material.setFilePath(dateDir + "/" + storedName);
        material.setFileName(originalName);
        material.setExtendName(extend);
        material.setFileSize(file.getSize());
        material.setUploaderId(userId);
        material.setDownloadCount(0);
        material.setThanksCount(0);
        material.setStatus(0);
        String now = DateUtil.getCurrentTime();
        material.setCreateTime(now);
        material.setUpdateTime(now);
        save(material);
        return material.getMaterialId();
    }

    // ---------------------------------------------------------------- 列表 / 详情

    public RestResult<MaterialListVO> list(Long courseId, Integer type, String keyword, String sort,
                                           long currentPage, long pageCount) {
        Page<Material> pageParam = new Page<>(currentPage < 1 ? 1 : currentPage, pageCount < 1 ? 10 : pageCount);
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Material::getStatus, 0);
        if (courseId != null) {
            wrapper.eq(Material::getCourseId, courseId);
        }
        if (type != null) {
            wrapper.eq(Material::getType, type);
        }
        if (StringUtils.isNotBlank(keyword)) {
            String key = keyword.trim();
            wrapper.and(w -> w.like(Material::getTitle, key).or().like(Material::getDescription, key));
        }
        if ("hot".equals(sort)) {
            wrapper.orderByDesc(Material::getDownloadCount);
        } else {
            wrapper.orderByDesc(Material::getCreateTime);
        }
        IPage<Material> result = page(pageParam, wrapper);
        List<MaterialListVO> vos = toListVOs(result.getRecords());
        return RestResult.success().dataList(vos, result.getTotal());
    }

    public RestResult<MaterialListVO> adminList(String keyword, Integer status, long currentPage, long pageCount) {
        Page<Material> pageParam = new Page<>(currentPage < 1 ? 1 : currentPage, pageCount < 1 ? 10 : pageCount);
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Material::getStatus, status);
        }
        if (StringUtils.isNotBlank(keyword)) {
            String key = keyword.trim();
            wrapper.and(w -> w.like(Material::getTitle, key).or().like(Material::getDescription, key));
        }
        wrapper.orderByDesc(Material::getCreateTime);
        IPage<Material> result = page(pageParam, wrapper);
        List<MaterialListVO> vos = toListVOs(result.getRecords());
        return RestResult.success().dataList(vos, result.getTotal());
    }

    public RestResult<MaterialListVO> my(String userId, Integer status, long currentPage, long pageCount) {
        Page<Material> pageParam = new Page<>(currentPage < 1 ? 1 : currentPage, pageCount < 1 ? 10 : pageCount);
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Material::getUploaderId, userId);
        if (status != null) {
            wrapper.eq(Material::getStatus, status);
        }
        wrapper.orderByDesc(Material::getCreateTime);
        IPage<Material> result = page(pageParam, wrapper);
        List<MaterialListVO> vos = toListVOs(result.getRecords());
        return RestResult.success().dataList(vos, result.getTotal());
    }

    public RestResult<HotMaterialVO> hot(int limit) {
        if (limit < 1 || limit > 20) {
            limit = 5;
        }
        List<HotMaterialVO> list = materialMapper.selectHotMaterials(limit);
        return RestResult.success().dataList(list, list.size());
    }

    public MaterialDetailVO detail(String materialId, String userIdOrNull) {
        Material material = getById(materialId);
        if (material == null) {
            throw BusinessException.notFound("资料不存在");
        }
        MaterialDetailVO vo = new MaterialDetailVO();
        BeanUtil.copyProperties(material, vo);
        Course course = courseMapper.selectById(material.getCourseId());
        vo.setCourseName(course == null ? null : course.getCourseName());
        vo.setUploaderName(userNames(java.util.Collections.singleton(material.getUploaderId())).get(material.getUploaderId()));
        vo.setTypeName(typeName(material.getType()));
        vo.setCommentCount(countComments(materialId));
        boolean thanksed = false;
        if (userIdOrNull != null) {
            Long count = thanksRecordMapper.selectCount(new LambdaQueryWrapper<ThanksRecord>()
                    .eq(ThanksRecord::getUserId, userIdOrNull)
                    .eq(ThanksRecord::getMaterialId, materialId));
            thanksed = count != null && count > 0;
        }
        vo.setThanksed(thanksed);
        return vo;
    }

    // ---------------------------------------------------------------- 下载 / 预览

    public void download(String materialId, String userId, HttpServletResponse response) {
        Material material = getById(materialId);
        if (material == null) {
            throw BusinessException.notFound("资料不存在");
        }
        if (material.getStatus() != null && material.getStatus() == 1) {
            throw BusinessException.badRequest("资料已下架");
        }
        File file = resolveFile(material.getFilePath());
        if (!file.exists()) {
            throw BusinessException.notFound("文件不存在");
        }
        boolean counted = false;
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        Long count = downloadRecordMapper.selectCount(new LambdaQueryWrapper<DownloadRecord>()
                .eq(DownloadRecord::getUserId, userId)
                .eq(DownloadRecord::getMaterialId, materialId)
                .eq(DownloadRecord::getDownloadDate, today));
        if (count == null || count == 0) {
            DownloadRecord record = new DownloadRecord();
            record.setUserId(userId);
            record.setMaterialId(materialId);
            record.setDownloadDate(today);
            record.setCreateTime(DateUtil.getCurrentTime());
            try {
                downloadRecordMapper.insert(record);
                update(new LambdaUpdateWrapper<Material>()
                        .setSql("downloadCount = downloadCount + 1")
                        .eq(Material::getMaterialId, materialId));
                counted = true;
            } catch (DuplicateKeyException ignored) {
                // 并发重复下载，不重复计数
            }
        }
        response.setHeader("X-Download-Counted", String.valueOf(counted));
        writeFile(material, file, response, true);
    }

    public void preview(String materialId, HttpServletResponse response) {
        Material material = getById(materialId);
        if (material == null) {
            throw BusinessException.notFound("资料不存在");
        }
        File file = resolveFile(material.getFilePath());
        if (!file.exists()) {
            throw BusinessException.notFound("文件不存在");
        }
        writeFile(material, file, response, false);
    }

    private void writeFile(Material material, File file, HttpServletResponse response, boolean download) {
        try {
            String encoded = URLEncoder.encode(material.getFileName(), "UTF-8").replace("+", "%20");
            response.setContentType(download ? "application/octet-stream" : mimeType(material.getExtendName()));
            response.setHeader("Content-Disposition",
                    (download ? "attachment" : "inline") + "; filename=\"" + encoded + "\"; filename*=UTF-8''" + encoded);
            response.setContentLengthLong(file.length());
            try (InputStream in = new FileInputStream(file); OutputStream out = response.getOutputStream()) {
                IOUtils.copy(in, out);
                out.flush();
            }
        } catch (IOException e) {
            throw new BusinessException(500, "文件读取失败：" + e.getMessage());
        }
    }

    private String mimeType(String extend) {
        if (extend == null) {
            return "application/octet-stream";
        }
        switch (extend.toLowerCase()) {
            case "png": return "image/png";
            case "jpg":
            case "jpeg": return "image/jpeg";
            case "gif": return "image/gif";
            case "webp": return "image/webp";
            case "bmp": return "image/bmp";
            case "svg": return "image/svg+xml";
            case "pdf": return "application/pdf";
            case "txt":
            case "md":
            case "java":
            case "js":
            case "css":
            case "json":
            case "xml":
            case "html":
            case "sql": return "text/plain; charset=utf-8";
            case "mp4": return "video/mp4";
            case "webm": return "video/webm";
            case "mp3": return "audio/mpeg";
            case "wav": return "audio/wav";
            case "flac": return "audio/flac";
            default: return "application/octet-stream";
        }
    }

    private File resolveFile(String relativePath) {
        if (StringUtils.isBlank(relativePath)) {
            throw BusinessException.notFound("文件不存在");
        }
        try {
            File root = new File(uploadPath).getCanonicalFile();
            File file = new File(root, relativePath).getCanonicalFile();
            if (!file.getPath().startsWith(root.getPath() + File.separator)) {
                throw BusinessException.forbidden("非法文件路径");
            }
            return file;
        } catch (IOException e) {
            throw new BusinessException(500, "文件路径错误");
        }
    }

    // ---------------------------------------------------------------- 感谢 / 评论

    @Transactional(rollbackFor = Exception.class)
    public void thanks(String materialId, String userId) {
        Material material = getById(materialId);
        if (material == null) {
            throw BusinessException.notFound("资料不存在");
        }
        Long count = thanksRecordMapper.selectCount(new LambdaQueryWrapper<ThanksRecord>()
                .eq(ThanksRecord::getUserId, userId)
                .eq(ThanksRecord::getMaterialId, materialId));
        if (count != null && count > 0) {
            throw BusinessException.conflict("已感谢过");
        }
        ThanksRecord record = new ThanksRecord();
        record.setUserId(userId);
        record.setMaterialId(materialId);
        record.setCreateTime(DateUtil.getCurrentTime());
        try {
            thanksRecordMapper.insert(record);
        } catch (DuplicateKeyException e) {
            throw BusinessException.conflict("已感谢过");
        }
        update(new LambdaUpdateWrapper<Material>()
                .setSql("thanksCount = thanksCount + 1")
                .eq(Material::getMaterialId, materialId));
    }

    public RestResult<CommentVO> comments(String materialId, long currentPage, long pageCount) {
        if (getById(materialId) == null) {
            throw BusinessException.notFound("资料不存在");
        }
        Page<Comment> pageParam = new Page<>(currentPage < 1 ? 1 : currentPage, pageCount < 1 ? 10 : pageCount);
        IPage<Comment> result = commentMapper.selectPage(pageParam, new LambdaQueryWrapper<Comment>()
                .eq(Comment::getMaterialId, materialId)
                .orderByAsc(Comment::getCreateTime)
                .orderByAsc(Comment::getCommentId));
        Set<String> userIds = new HashSet<>();
        for (Comment comment : result.getRecords()) {
            userIds.add(comment.getUserId());
        }
        Map<String, String> names = userNames(userIds);
        List<CommentVO> vos = new ArrayList<>();
        for (Comment comment : result.getRecords()) {
            CommentVO vo = new CommentVO();
            BeanUtil.copyProperties(comment, vo);
            vo.setUserName(names.get(comment.getUserId()));
            vos.add(vo);
        }
        return RestResult.success().dataList(vos, result.getTotal());
    }

    @Transactional(rollbackFor = Exception.class)
    public void comment(CommentDTO dto, String userId) {
        if (dto == null || StringUtils.isBlank(dto.getMaterialId())) {
            throw BusinessException.badRequest("参数错误");
        }
        String content = dto.getContent() == null ? "" : dto.getContent().trim();
        if (content.isEmpty()) {
            throw BusinessException.badRequest("评论内容不能为空");
        }
        if (content.length() > 500) {
            throw BusinessException.badRequest("评论最多 500 字");
        }
        Material material = getById(dto.getMaterialId());
        if (material == null) {
            throw BusinessException.notFound("资料不存在");
        }
        if (dto.getParentId() != null) {
            Comment parent = commentMapper.selectById(dto.getParentId());
            if (parent == null || !parent.getMaterialId().equals(material.getMaterialId())) {
                throw BusinessException.badRequest("回复的评论不存在");
            }
            if (!material.getUploaderId().equals(userId)) {
                throw BusinessException.forbidden("只有资料作者可以回复");
            }
        }
        Comment comment = new Comment();
        comment.setMaterialId(dto.getMaterialId());
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setParentId(dto.getParentId());
        comment.setCreateTime(DateUtil.getCurrentTime());
        commentMapper.insert(comment);
    }

    // ---------------------------------------------------------------- 编辑 / 上下架

    @Transactional(rollbackFor = Exception.class)
    public void updateMaterial(String materialId, MaterialUpdateDTO dto, String userId, boolean admin) {
        Material material = getById(materialId);
        if (material == null) {
            throw BusinessException.notFound("资料不存在");
        }
        if (!admin && !material.getUploaderId().equals(userId)) {
            throw BusinessException.forbidden("只能修改自己的资料");
        }
        if (dto == null || StringUtils.isBlank(dto.getTitle())) {
            throw BusinessException.badRequest("标题不能为空");
        }
        if (dto.getCourseId() != null && courseMapper.selectById(dto.getCourseId()) == null) {
            throw BusinessException.badRequest("课程不存在");
        }
        LambdaUpdateWrapper<Material> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Material::getMaterialId, materialId)
                .set(Material::getTitle, dto.getTitle().trim())
                .set(Material::getMajor, dto.getMajor())
                .set(Material::getGrade, dto.getGrade())
                .set(Material::getDescription, dto.getDescription())
                .set(Material::getUpdateTime, DateUtil.getCurrentTime());
        if (dto.getCourseId() != null) {
            wrapper.set(Material::getCourseId, dto.getCourseId());
        }
        if (dto.getType() != null && dto.getType() >= 1 && dto.getType() <= 5) {
            wrapper.set(Material::getType, dto.getType());
        }
        update(wrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public void setStatus(String materialId, int status, String reason, String operatorId, boolean admin) {
        Material material = getById(materialId);
        if (material == null) {
            throw BusinessException.notFound("资料不存在");
        }
        if (!admin && !material.getUploaderId().equals(operatorId)) {
            throw BusinessException.forbidden("只能操作自己的资料");
        }
        String finalReason = reason;
        if (status == 1 && StringUtils.isBlank(finalReason)) {
            finalReason = admin ? "管理员下架" : "作者下架";
        }
        LambdaUpdateWrapper<Material> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Material::getMaterialId, materialId)
                .set(Material::getStatus, status)
                .set(Material::getOfflineReason, status == 1 ? finalReason : null)
                .set(Material::getOfflineUserId, status == 1 ? operatorId : null)
                .set(Material::getOfflineTime, status == 1 ? DateUtil.getCurrentTime() : null)
                .set(Material::getUpdateTime, DateUtil.getCurrentTime());
        update(wrapper);
    }

    // ---------------------------------------------------------------- 工具

    private List<MaterialListVO> toListVOs(List<Material> list) {
        List<MaterialListVO> vos = new ArrayList<>();
        if (list == null || list.isEmpty()) {
            return vos;
        }
        Set<Long> courseIds = new HashSet<>();
        Set<String> userIds = new HashSet<>();
        for (Material material : list) {
            if (material.getCourseId() != null) {
                courseIds.add(material.getCourseId());
            }
            if (material.getUploaderId() != null) {
                userIds.add(material.getUploaderId());
            }
        }
        Map<Long, String> courseNames = new HashMap<>();
        if (!courseIds.isEmpty()) {
            for (Course course : courseMapper.selectBatchIds(courseIds)) {
                courseNames.put(course.getCourseId(), course.getCourseName());
            }
        }
        Map<String, String> names = userNames(userIds);
        for (Material material : list) {
            MaterialListVO vo = new MaterialListVO();
            BeanUtil.copyProperties(material, vo);
            vo.setCourseName(courseNames.get(material.getCourseId()));
            vo.setUploaderName(names.get(material.getUploaderId()));
            vo.setTypeName(typeName(material.getType()));
            vo.setCommentCount(countComments(material.getMaterialId()));
            vos.add(vo);
        }
        return vos;
    }

    private Map<String, String> userNames(Set<String> userIds) {
        Map<String, String> names = new HashMap<>();
        if (userIds == null || userIds.isEmpty()) {
            return names;
        }
        for (UserBean user : userMapper.selectBatchIds(userIds)) {
            names.put(user.getUserId(), user.getUsername());
        }
        return names;
    }

    private Long countComments(String materialId) {
        return commentMapper.selectCount(new LambdaQueryWrapper<Comment>().eq(Comment::getMaterialId, materialId));
    }
}
