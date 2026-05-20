package com.example.studyblog.controller.publicapi;

import com.example.studyblog.common.api.Result;
import com.example.studyblog.service.ResourceCollectionService;
import com.example.studyblog.service.ResourceItemService;
import com.example.studyblog.vo.resource.ResourceCollectionVO;
import com.example.studyblog.vo.resource.ResourceItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "公开资源接口")
@RestController
@RequestMapping("/api/public/resources")
public class PublicResourceController {

    private final ResourceCollectionService resourceCollectionService;
    private final ResourceItemService resourceItemService;

    public PublicResourceController(ResourceCollectionService resourceCollectionService, ResourceItemService resourceItemService) {
        this.resourceCollectionService = resourceCollectionService;
        this.resourceItemService = resourceItemService;
    }

    @Operation(summary = "获取资源分组列表")
    @GetMapping
    public Result<List<ResourceCollectionVO>> list() {
        return Result.success(resourceCollectionService.getPublicCollections(true));
    }

    @Operation(summary = "获取某分组下资源项")
    @GetMapping("/{collectionId}/items")
    public Result<List<ResourceItemVO>> items(@PathVariable Long collectionId) {
        return Result.success(resourceItemService.getByCollectionId(collectionId));
    }
}
