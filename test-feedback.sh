#!/bin/bash
set -e

BASE_URL="http://localhost:8080/api"

echo "=== 测试玩家留言板功能 ==="

# 1. 测试公开留言API
echo -e "\n1. 测试公开留言API"
curl -s "$BASE_URL/feedback/public?limit=5" | head -c 300
echo ""

# 2. 管理员登录
echo -e "\n2. 管理员登录"
ADMIN_TOKEN=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin123"}' | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
echo "管理员Token: $ADMIN_TOKEN"

# 3. 用户登录
echo -e "\n3. 用户登录"
USER_TOKEN=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"Steve_Pro","password":"123456"}' | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
echo "用户Token: $USER_TOKEN"

# 4. 测试未登录用户无法发表留言
echo -e "\n4. 测试未登录用户无法发表留言"
curl -s -X POST "$BASE_URL/feedback" \
  -H "Content-Type: application/json" \
  -d '{"content":"测试留言"}'

# 5. 测试已登录用户发表留言
echo -e "\n5. 测试已登录用户发表留言"
curl -s -X POST "$BASE_URL/feedback" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $USER_TOKEN" \
  -d '{"content":"这是一条测试留言，希望服务器能增加更多有趣的功能！","contact":"discord: Steve_Pro#1234"}'

# 6. 测试管理员获取留言列表
echo -e "\n6. 测试管理员获取留言列表"
curl -s -H "Authorization: Bearer $ADMIN_TOKEN" "$BASE_URL/feedback?page=1&size=5" | head -c 500
echo ""

# 7. 测试管理员搜索功能
echo -e "\n7. 测试管理员搜索功能"
KEYWORD=$(echo -n "测试" | xxd -p | tr -d '\n' | sed 's/\(..\)/%\1/g')
curl -s -H "Authorization: Bearer $ADMIN_TOKEN" "$BASE_URL/feedback?page=1&size=5&keyword=$KEYWORD" | head -c 500
echo ""

# 8. 获取最新留言ID
echo -e "\n8. 获取最新留言ID"
FEEDBACK_ID=$(curl -s -H "Authorization: Bearer $ADMIN_TOKEN" "$BASE_URL/feedback?page=1&size=1" | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)
echo "最新留言ID: $FEEDBACK_ID"

# 9. 测试管理员回复留言
echo -e "\n9. 测试管理员回复留言"
curl -s -X PUT "$BASE_URL/feedback/$FEEDBACK_ID/reply" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{"reply":"感谢您的反馈！我们会认真考虑您的建议。","status":1}'

# 10. 验证回复是否显示在公开API中
echo -e "\n10. 验证回复是否显示在公开API中"
curl -s "$BASE_URL/feedback/public?limit=1" | head -c 600
echo ""

echo -e "\n=== 测试完成 ==="
