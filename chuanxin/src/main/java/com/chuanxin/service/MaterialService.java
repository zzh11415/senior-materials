package com.chuanxin.service;

import com.chuanxin.common.BizException;
import com.chuanxin.common.ResultCode;
import com.chuanxin.dto.AuditDto;
import com.chuanxin.dto.MaterialUpdateDto;
import com.chuanxin.entity.Course;
import com.chuanxin.entity.DownloadRecord;
import com.chuanxin.entity.Material;
import com.chuanxin.entity.User;
import com.chuanxin.enums.MaterialStatus;
import com.chuanxin.enums.MaterialType;
import com.chuanxin.repository.CourseRepository;
import com.chuanxin.repository.DownloadRecordRepository;
import com.chuanxin.repository.MaterialRepository;
import com.chuanxin.repository.UserRepository;
import com.chuanxin.util.FileValidator;
import com.chuanxin.vo.MaterialVO;
import com.chuanxin.vo.PageResult;
import jakarta.persistence.criteria.Predicate;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 资料业务：上传、列表、详情、预览、下载（防刷计数）
 */
@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final DownloadRecordRepository downloadRecordRepository;
    private final FileStorageService fileStorageService;

    @Value("${chuanxin.max-file-size:209715200}")
    private long maxFileSize;

    // ---------------------------------------------------------------- 查询

    public PageResult<MaterialVO> page(Long courseId, Integer type, String keyword, int page, int size) {
        Pageable pageable = pageable(page, size);
        Specification<Material> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), MaterialStatus.ONLINE.getCode()));
            if (courseId != null) {
                predicates.add(cb.equal(root.get("courseId"), courseId));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(cb.or(cb.like(root.get("title"), like), cb.like(root.get("description"), like)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Material> result = materialRepository.findAll(spec, pageable);
        return PageResult.of(result, toVOs(result.getContent()));
    }

    public PageResult<MaterialVO> my(Long uploaderId, Integer status, int page, int size) {
        Pageable pageable = pageable(page, size);
        Specification<Material> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("uploaderId"), uploaderId));
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Material> result = materialRepository.findAll(spec, pageable);
        return PageResult.of(result, toVOs(result.getContent()));
    }

    public MaterialVO detail(Long id) {
        return toVO(findById(id));
    }

    /**
     * 创新功能 C02 热门榜：按「下载数 + 2×感谢数」加权排序的上架资料 Top N
     */
    public List<MaterialVO> hot(int limit) {
        int safeLimit = (limit <= 0 || limit > 50) ? 10 : limit;
        return toVOs(materialRepository.findHot(PageRequest.of(0, safeLimit)));
    }

    /** 管理端列表：可按关键词 / 状态筛选，包含已下架 */
    public PageResult<MaterialVO> adminPage(String keyword, Integer status, int page, int size) {
        Pageable pageable = pageable(page, size);
        Specification<Material> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(cb.or(cb.like(root.get("title"), like), cb.like(root.get("description"), like)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Material> result = materialRepository.findAll(spec, pageable);
        return PageResult.of(result, toVOs(result.getContent()));
    }

    // ---------------------------------------------------------------- 作者操作

    /** 作者修改自己的资料（标题/课程/类型/专业/年级/描述） */
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, Long userId, MaterialUpdateDto dto) {
        Material material = findById(id);
        requireOwner(material, userId);
        if (dto.getTitle() != null) {
            String title = dto.getTitle().trim();
            if (title.isEmpty()) {
                throw new BizException(ResultCode.BAD_REQUEST, "标题不能为空");
            }
            if (title.length() > 100) {
                throw new BizException(ResultCode.BAD_REQUEST, "标题最多 100 字");
            }
            material.setTitle(title);
        }
        if (dto.getCourseId() != null) {
            if (!courseRepository.existsById(dto.getCourseId())) {
                throw new BizException(ResultCode.COURSE_NOT_FOUND);
            }
            material.setCourseId(dto.getCourseId());
        }
        if (dto.getType() != null) {
            material.setType(MaterialType.of(dto.getType()).getCode());
        }
        if (dto.getMajor() != null) {
            material.setMajor(dto.getMajor());
        }
        if (dto.getGrade() != null) {
            material.setGrade(dto.getGrade());
        }
        if (dto.getDescription() != null) {
            material.setDescription(dto.getDescription());
        }
        materialRepository.save(material);
    }

    /** 作者下架自己的资料 */
    @Transactional(rollbackFor = Exception.class)
    public void offline(Long id, Long userId) {
        Material material = findById(id);
        requireOwner(material, userId);
        material.setStatus(MaterialStatus.OFFLINE.getCode());
        material.setOfflineReason("作者下架");
        material.setOfflineUserId(userId);
        material.setOfflineTime(LocalDateTime.now());
        materialRepository.save(material);
    }

    /** 作者重新上架自己的资料 */
    @Transactional(rollbackFor = Exception.class)
    public void online(Long id, Long userId) {
        Material material = findById(id);
        requireOwner(material, userId);
        material.setStatus(MaterialStatus.ONLINE.getCode());
        material.setOfflineReason(null);
        material.setOfflineUserId(null);
        material.setOfflineTime(null);
        materialRepository.save(material);
    }

    private void requireOwner(Material material, Long userId) {
        if (!material.getUploaderId().equals(userId)) {
            throw new BizException(ResultCode.FORBIDDEN, "只能操作自己上传的资料");
        }
    }

    // ---------------------------------------------------------------- 管理端审核

    /** 管理员审核：status 0 恢复 / 1 下架（下架必须填写原因），不改资料内容 */
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, Long adminId, AuditDto dto) {
        Material material = findById(id);
        Integer status = dto.getStatus();
        if (status == null || (!status.equals(MaterialStatus.ONLINE.getCode())
                && !status.equals(MaterialStatus.OFFLINE.getCode()))) {
            throw new BizException(ResultCode.BAD_REQUEST, "status 只能为 0 或 1");
        }
        if (status.equals(MaterialStatus.OFFLINE.getCode())) {
            String reason = dto.getReason() == null ? null : dto.getReason().trim();
            if (reason == null || reason.isEmpty()) {
                throw new BizException(ResultCode.BAD_REQUEST, "下架必须填写原因");
            }
            if (reason.length() > 255) {
                throw new BizException(ResultCode.BAD_REQUEST, "下架原因最多 255 字");
            }
            material.setStatus(MaterialStatus.OFFLINE.getCode());
            material.setOfflineReason(reason);
            material.setOfflineUserId(adminId);
            material.setOfflineTime(LocalDateTime.now());
        } else {
            material.setStatus(MaterialStatus.ONLINE.getCode());
            material.setOfflineReason(null);
            material.setOfflineUserId(null);
            material.setOfflineTime(null);
        }
        materialRepository.save(material);
    }

    // ---------------------------------------------------------------- 上传

    @Transactional(rollbackFor = Exception.class)
    public Long upload(MultipartFile file, String title, Long courseId, Integer type,
                       String major, String grade, String description, Long uploaderId) {
        if (title == null || title.isBlank()) {
            throw new BizException(ResultCode.BAD_REQUEST, "标题不能为空");
        }
        if (title.length() > 100) {
            throw new BizException(ResultCode.BAD_REQUEST, "标题最多 100 字");
        }
        Course course = courseId == null ? null : courseRepository.findById(courseId).orElse(null);
        if (course == null) {
            throw new BizException(ResultCode.COURSE_NOT_FOUND);
        }
        FileValidator.validateMaterial(file, maxFileSize);

        String storedPath = fileStorageService.save(file, "material");
        Material material = new Material();
        material.setTitle(title.trim());
        material.setCourseId(courseId);
        material.setType(MaterialType.of(type).getCode());
        material.setMajor(major);
        material.setGrade(grade);
        material.setDescription(description);
        material.setFileUrl(storedPath);
        material.setFileName(file.getOriginalFilename());
        material.setExtendName(FileValidator.extension(file.getOriginalFilename()));
        material.setFileSize(file.getSize());
        material.setUploaderId(uploaderId);
        material.setDownloadCount(0);
        material.setThanksCount(0);
        material.setStatus(MaterialStatus.ONLINE.getCode());
        materialRepository.save(material);
        return material.getId();
    }

    // ---------------------------------------------------------------- 预览 / 下载

    public void preview(Long id, HttpServletResponse response) {
        Material material = findById(id);
        // 已下架资料不允许公开预览，避免通过直链绕过下架
        if (MaterialStatus.OFFLINE.getCode().equals(material.getStatus())) {
            throw new BizException(ResultCode.BAD_REQUEST, "资料已下架");
        }
        writeToResponse(material, response, false);
    }

    @Transactional(rollbackFor = Exception.class)
    public void download(Long id, Long userId, HttpServletResponse response) {
        Material material = findById(id);
        if (MaterialStatus.OFFLINE.getCode().equals(material.getStatus())) {
            throw new BizException(ResultCode.BAD_REQUEST, "资料已下架");
        }
        String today = LocalDate.now().toString();
        if (!downloadRecordRepository.existsByUserIdAndMaterialIdAndDownloadDate(userId, id, today)) {
            try {
                downloadRecordRepository.saveAndFlush(new DownloadRecord(userId, id, today));
                materialRepository.incrementDownloadCount(id);
            } catch (DataIntegrityViolationException ignored) {
                // 并发重复下载：唯一索引兜底，不重复计数
            }
        }
        writeToResponse(material, response, true);
    }

    private void writeToResponse(Material material, HttpServletResponse response, boolean download) {
        try (InputStream in = fileStorageService.open(material.getFileUrl());
             OutputStream out = response.getOutputStream()) {
            String encoded = URLEncoder.encode(material.getFileName(), StandardCharsets.UTF_8).replace("+", "%20");
            response.setContentType(download ? "application/octet-stream" : mimeType(material.getExtendName()));
            response.setHeader("Content-Disposition",
                    (download ? "attachment" : "inline") + "; filename=\"" + encoded + "\"; filename*=UTF-8''" + encoded);
            in.transferTo(out);
            out.flush();
        } catch (IOException e) {
            throw new BizException(ResultCode.SERVER_ERROR, "文件读取失败");
        }
    }

    private String mimeType(String extend) {
        if (extend == null) {
            return "application/octet-stream";
        }
        return switch (extend.toLowerCase()) {
            case "png" -> "image/png";
            case "jpg", "jpeg" -> "image/jpeg";
            case "gif" -> "image/gif";
            case "webp" -> "image/webp";
            case "bmp" -> "image/bmp";
            case "svg" -> "image/svg+xml";
            case "pdf" -> "application/pdf";
            case "txt", "md", "java", "js", "css", "json", "xml", "html", "sql" -> "text/plain; charset=utf-8";
            case "mp4" -> "video/mp4";
            case "webm" -> "video/webm";
            case "mp3" -> "audio/mpeg";
            case "wav" -> "audio/wav";
            case "flac" -> "audio/flac";
            default -> "application/octet-stream";
        };
    }

    // ---------------------------------------------------------------- 工具

    private Pageable pageable(int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = (size <= 0 || size > 50) ? 10 : size;
        return PageRequest.of(safePage - 1, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private Material findById(Long id) {
        return materialRepository.findById(id)
                .orElseThrow(() -> new BizException(ResultCode.MATERIAL_NOT_FOUND));
    }

    private MaterialVO toVO(Material material) {
        return toVOs(List.of(material)).get(0);
    }

    private List<MaterialVO> toVOs(List<Material> materials) {
        List<MaterialVO> result = new ArrayList<>();
        if (materials == null || materials.isEmpty()) {
            return result;
        }
        Set<Long> courseIds = new HashSet<>();
        Set<Long> userIds = new HashSet<>();
        for (Material material : materials) {
            courseIds.add(material.getCourseId());
            userIds.add(material.getUploaderId());
        }
        Map<Long, String> courseNames = new HashMap<>();
        for (Course course : courseRepository.findAllById(courseIds)) {
            courseNames.put(course.getId(), course.getCourseName());
        }
        Map<Long, String> userNames = new HashMap<>();
        for (User user : userRepository.findAllById(userIds)) {
            userNames.put(user.getId(), user.getUsername());
        }
        for (Material material : materials) {
            MaterialVO vo = new MaterialVO();
            vo.setId(material.getId());
            vo.setTitle(material.getTitle());
            vo.setCourseId(material.getCourseId());
            vo.setCourseName(courseNames.get(material.getCourseId()));
            vo.setType(material.getType());
            vo.setTypeName(material.typeName());
            vo.setMajor(material.getMajor());
            vo.setGrade(material.getGrade());
            vo.setDescription(material.getDescription());
            vo.setFileName(material.getFileName());
            vo.setExtendName(material.getExtendName());
            vo.setFileSize(material.getFileSize());
            vo.setUploaderId(material.getUploaderId());
            vo.setUploaderName(userNames.get(material.getUploaderId()));
            vo.setDownloadCount(material.getDownloadCount());
            vo.setThanksCount(material.getThanksCount());
            vo.setStatus(material.getStatus());
            vo.setOfflineReason(material.getOfflineReason());
            vo.setCreatedAt(material.getCreatedAt());
            result.add(vo);
        }
        return result;
    }
}
