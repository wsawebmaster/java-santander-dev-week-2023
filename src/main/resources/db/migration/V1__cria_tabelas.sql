-- Estrutura inicial, igual à que o Hibernate criou no banco da Railway.
-- Não altere este arquivo depois de publicado: para mudar o banco, crie o V2.

create table tb_account (
    id bigserial primary key,
    agency varchar(255),
    balance numeric(13,2),
    additional_limit numeric(13,2),
    number varchar(255),
    constraint uk_5r88eemotwgru6k0ilqb2ledh unique (number)
);

create table tb_card (
    id bigserial primary key,
    available_limit numeric(13,2),
    number varchar(255),
    constraint uk_71004yfeo6ocf4r3svr4gncue unique (number)
);

create table tb_feature (
    id bigserial primary key,
    description varchar(255),
    icon varchar(255)
);

create table tb_news (
    id bigserial primary key,
    description varchar(255),
    icon varchar(255)
);

create table tb_user (
    id bigserial primary key,
    name varchar(255),
    account_id bigint,
    card_id bigint,
    constraint uk_q1x0f72f9moqg7lj3borrsvmc unique (account_id),
    constraint uk_by594osural4erfhabsgr8151 unique (card_id),
    constraint fknflkc1qteu324uj0s1lsutf9v foreign key (account_id) references tb_account (id),
    constraint fk25c0798kw3obdy5ang8bwhlts foreign key (card_id) references tb_card (id)
);

create table tb_user_features (
    tb_user_id bigint not null,
    features_id bigint not null,
    constraint uk_cp4fh4gk0m2mgbqgrnm2c7fd6 unique (features_id),
    constraint fk6nc49qfqjivcn58odkr6f2cth foreign key (tb_user_id) references tb_user (id),
    constraint fk8kpv58ldscqxgujfur060r1fv foreign key (features_id) references tb_feature (id)
);

create table tb_user_news (
    tb_user_id bigint not null,
    news_id bigint not null,
    constraint uk_rfru7tbf3pulu3yhqd5c1skqc unique (news_id),
    constraint fka9s87sc7hq9oh1vgg87o6xl2l foreign key (tb_user_id) references tb_user (id),
    constraint fkgcv9qa50fhx9yredwgims5r24 foreign key (news_id) references tb_news (id)
);
