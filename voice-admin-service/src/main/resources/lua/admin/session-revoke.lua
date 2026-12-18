-- 后台签退时只撤销指定账号的这一枚令牌，保留其他登录。
-- KEYS[1] 是会话键，KEYS[2] 是账号的令牌有序集合，ARGV[1] 是令牌哈希。
-- 实际删除会话返回 1，索引不匹配或会话已不存在返回 0。

-- ZREM 返回移除的成员数。只有从该账号的索引中移除了令牌，才允许删除对应会话。
if redis.call('ZREM',KEYS[2],ARGV[1])==1 then return redis.call('DEL',KEYS[1]) end
-- 重复签退不会再次删除会话。
return 0
