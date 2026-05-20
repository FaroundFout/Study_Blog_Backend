package com.example.studyblog.dto.friendlink;

import com.example.studyblog.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class FriendLinkQueryRequest extends PageQuery {

    private String keyword;
    private String status;
}
