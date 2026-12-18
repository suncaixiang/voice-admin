-- 后台请求通过认证后，延长仍属于该账号的会话和索引的有效期。
-- KEYS[1] 是会话键，KEYS[2] 是账号的令牌有序集合。
-- ARGV[1] 是令牌哈希，[2] 是续期毫秒数，[3] 是发起请求的账号主键。
-- 续期成功返回 1，会话已失效或账号不匹配返回 0。

local raw=redis.call('GET',KEYS[1])
-- 会话首行是账号主键。签退可能发生在请求认证之后，必须在写入前再次核对。
if not raw or string.match(raw,'^(%d+)')~=ARGV[3] then return 0 end
-- PEXPIRE 只延长已有会话。随后同步更新索引中的截止时间，避免有效令牌被提前清理。
redis.call('PEXPIRE',KEYS[1],ARGV[2])
-- @include shared/index.lua
