create table news
(
    id           bigint auto_increment comment '新闻ID'
        primary key,
    user_id      bigint                              not null comment '发表人ID',
    title        varchar(60)                         not null comment '新闻标题',
    content      text                                not null comment '文章内容',
    image        varchar(255)                        null comment '图片URL',
    category     varchar(20)                         not null comment '文章分类',
    created_time timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    like_count   int       default 0                 null comment '点赞数'
)
    comment '新闻表' collate = utf8mb4_unicode_ci;

create table system_log
(
    id        bigint auto_increment comment '日志ID'
        primary key,
    email     varchar(50)                         not null comment '调用的邮箱',
    method    varchar(100)                        not null comment '调用的方法名',
    call_time timestamp default CURRENT_TIMESTAMP null comment '调用时间'
)
    comment '系统调用日志表' collate = utf8mb4_unicode_ci;

create table user
(
    id           bigint auto_increment
        primary key,
    email        varchar(50)                         not null comment '邮箱',
    password     varchar(100)                        not null comment '密码',
    username     varchar(50)                         not null comment '用户名',
    create_time  timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    sex          char                                null comment '性别：男/女/空',
    introduction text                                null comment '个人介绍',
    constraint idx_email
        unique (email)
)
    comment '用户表' collate = utf8mb4_unicode_ci;

create table user_likes
(
    id           bigint auto_increment
        primary key,
    email        varchar(50)                         not null comment '用户邮箱',
    news_id      bigint                              not null comment '新闻ID',
    created_time timestamp default CURRENT_TIMESTAMP null comment '点赞时间',
    constraint uk_email_news
        unique (email, news_id),
    constraint fk_likes_news
        foreign key (news_id) references news (id)
            on delete cascade,
    constraint fk_likes_user_email
        foreign key (email) references user (email)
            on delete cascade
)
    comment '用户点赞记录表' collate = utf8mb4_unicode_ci;

-- 好友申请表
create table friend_requests
(
    id          bigint auto_increment primary key comment '申请ID',
    sender_id   bigint                             not null comment '发送者ID',
    receiver_id bigint                             not null comment '接收者ID',
    status      varchar(20) default 'PENDING'      not null comment '状态: PENDING/ACCEPTED/REJECTED',
    created_time timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    updated_time timestamp default CURRENT_TIMESTAMP null comment '更新时间'
) comment '好友申请表' collate = utf8mb4_unicode_ci;

-- 好友关系表
create table friendships
(
    id           bigint auto_increment primary key comment '关系ID',
    user_id      bigint                             not null comment '用户ID',
    friend_id    bigint                             not null comment '好友ID',
    created_time timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    constraint uk_user_friend unique (user_id, friend_id)
) comment '好友关系表' collate = utf8mb4_unicode_ci;

-- 私信表
create table private_messages
(
    id          bigint auto_increment primary key comment '消息ID',
    sender_id   bigint                             not null comment '发送者ID',
    receiver_id bigint                             not null comment '接收者ID',
    content     text                                not null comment '消息内容',
    is_read     tinyint(1) default 0                null comment '是否已读',
    created_time timestamp default CURRENT_TIMESTAMP null comment '发送时间',
    index idx_sender_receiver (sender_id, receiver_id),
    index idx_receiver_sender (receiver_id, sender_id)
) comment '私信表' collate = utf8mb4_unicode_ci;
