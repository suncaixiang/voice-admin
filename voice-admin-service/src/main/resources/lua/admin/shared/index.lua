-- 后台签发和续期共用此片段。调用方已写好会话，这里维护账号下的令牌索引。
-- KEYS[2] 是账号的有序集合，ARGV[1] 是令牌哈希，ARGV[2] 是会话有效期毫秒数。
-- 片段位于入口末尾，返回 1 表示整个操作成功。

-- TIME 返回秒和微秒。统一换成 Redis 服务器的毫秒时间，避免不同应用节点的时钟偏差。
local t=redis.call('TIME')
local now=t[1]*1000+math.floor(t[2]/1000)
-- 分数是绝对到期时间。先移除已到期的令牌，包括恰好在当前毫秒到期的令牌。
redis.call('ZREMRANGEBYSCORE',KEYS[2],'-inf',now)
-- 同一哈希再次写入只更新分数。集合也设置有效期，账号停止活动后整份索引会自动回收。
redis.call('ZADD',KEYS[2],now+ARGV[2],ARGV[1])
redis.call('PEXPIRE',KEYS[2],ARGV[2])
return 1
