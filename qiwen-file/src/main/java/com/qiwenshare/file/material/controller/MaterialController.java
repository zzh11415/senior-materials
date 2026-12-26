package com.qiwenshare.file.material.controller;

import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.file.material.dto.CommentDTO;
import com.qiwenshare.file.material.dto.MaterialUpdateDTO;
import com.qiwenshare.file.material.service.MaterialService;
import com.qiwenshare.file.material.util.ChuanxinUserUtil;
import com.qiwenshare.file.material.vo.CommentVO;
import com.qiwenshare.file.material.vo.HotMaterialVO;
import com.qiwenshare.file.material.vo.MaterialDetailVO;
import com.qiwenshare.file.material.vo.MaterialListVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Collections;

/**
 * 传薪资料接口
 */
@RestController
@RequestMapping("/material")
public class MaterialController {

    @Resource
    private MaterialService materialService;
    @Resource
    private ChuanxinUserUtil userUtil;

    @PostMapping("/upload")
    public RestResult<Object> upload(@RequestParam("file") MultipartFile file,
                                     @RequestParam(value = "title", required = false) String title,
                                     @RequestParam(value = "courseId", required = false) Long courseId,
                                     @RequestParam(value = "type", required = false) Integer type,
                                     @RequestParam(value = "major", required = false) String major,
                                     @RequestParam(value = "grade", required = false) String grade,
                                     @RequestParam(value = "description", required = false) String description,
                                     HttpServletRequest request) {
        String userId = userUtil.requireUserId(request);
        String materialId = materialService.upload(file, title, courseId, type, major, grade, description, userId);
        return RestResult.success().data(Collections.singletonMap("materialId", materialId));
    }

    @GetMapping("/list")
    public RestResult<MaterialListVO> list(@RequestParam(value = "courseId", required = false) Long courseId,
                                           @RequestParam(value = "type", required = false) Integer type,
                                           @RequestParam(value = "keyword", required = false) String keyword,
                                           @RequestParam(value = "sort", required = false) String sort,
                                           @RequestParam(value = "currentPage", defaultValue = "1") long currentPage,
                                           @RequestParam(value = "pageCount", defaultValue = "10") long pageCount) {
        return materialService.list(courseId, type, keyword, sort, currentPage, pageCount);
    }

    @GetMapping("/hot")
    public RestResult<HotMaterialVO> hot(@RequestParam(value = "limit", defaultValue = "5") int limit) {
        return materialService.hot(limit);
    }

    @GetMapping("/detail/{materialId}")
    public RestResult<MaterialDetailVO> detail(@PathVariable("materialId") String materialId,
                                               HttpServletRequest request) {
        String userId = userUtil.getUserIdOrNull(request);
        return RestResult.success().data(materialService.detail(materialId, userId));
    }

    @GetMapping("/download/{materialId}")
    public void download(@PathVariable("materialId") String materialId,
                         HttpServletRequest request,
                         HttpServletResponse response) {
        String userId = userUtil.requireUserId(request);
        materialService.download(materialId, userId, response);
    }

    @GetMapping("/preview/{materialId}")
    public void preview(@PathVariable("materialId") String materialId,
                        HttpServletResponse response) {
        materialService.preview(materialId, response);
    }

    @PostMapping("/thanks/{materialId}")
    public RestResult<Object> thanks(@PathVariable("materialId") String materialId,
                                     HttpServletRequest request) {
        materialService.thanks(materialId, userUtil.requireUserId(request));
        return RestResult.success().message("感谢成功");
    }

    @GetMapping("/comments/{materialId}")
    public RestResult<CommentVO> comments(@PathVariable("materialId") String materialId,
                                          @RequestParam(value = "currentPage", defaultValue = "1") long currentPage,
                                          @RequestParam(value = "pageCount", defaultValue = "10") long pageCount) {
        return materialService.comments(materialId, currentPage, pageCount);
    }

    @PostMapping("/comment")
    public RestResult<Object> comment(@RequestBody CommentDTO dto, HttpServletRequest request) {
        materialService.comment(dto, userUtil.requireUserId(request));
        return RestResult.success().message("评论成功");
    }

    @GetMapping("/my")
    public RestResult<MaterialListVO> my(HttpServletRequest request,
                                         @RequestParam(value = "status", required = false) Integer status,
                                         @RequestParam(value = "currentPage", defaultValue = "1") long currentPage,
                                         @RequestParam(value = "pageCount", defaultValue = "10") long pageCount) {
        String userId = userUtil.requireUserId(request);
        return materialService.my(userId, status, currentPage, pageCount);
    }

    @PutMapping("/{materialId}")
    public RestResult<Object> update(@PathVariable("materialId") String materialId,
                                     @RequestBody MaterialUpdateDTO dto,
                                     HttpServletRequest request) {
        String userId = userUtil.requireUserId(request);
        materialService.updateMaterial(materialId, dto, userId, userUtil.isAdmin(userId));
        return RestResult.success().message("修改成功");
    }

    @PutMapping("/{materialId}/offline")
    public RestResult<Object> offline(@PathVariable("materialId") String materialId,
                                      HttpServletRequest request) {
        String userId = userUtil.requireUserId(request);
        materialService.setStatus(materialId, 1, null, userId, userUtil.isAdmin(userId));
        return RestResult.success().message("已下架");
    }

    @PutMapping("/{materialId}/online")
    public RestResult<Object> online(@PathVariable("materialId") String materialId,
                                     HttpServletRequest request) {
        String userId = userUtil.requireUserId(request);
        materialService.setStatus(materialId, 0, null, userId, userUtil.isAdmin(userId));
        return RestResult.success().message("已上架");
    }
}
