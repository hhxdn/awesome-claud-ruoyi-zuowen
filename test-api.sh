#!/bin/bash

echo "=========================="
echo "作文批改小程序 - 测试脚本"
echo "============================"

BASE_URL="http://localhost:8080"

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m'

# 测试健康检查
echo -e "\n1. 测试健康检查..."
response=$(curl -s -w "\n%{http_code}" "$BASE_URL/mini/api/composition/health")
http_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | head -n-1)

if [ "$http_code" = "200" ]; then
    echo -e "${GREEN}✅ 健康检查通过${NC}"
    echo "响应: $body"
else
    echo -e "${RED}❌ 健康检查失败 (HTTP $http_code)${NC}"
    exit 1
fi

# 测试提交作文批改
echo -e "\n2. 测试提交作文批改..."
response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/mini/api/composition/submit" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "gradeType": "小学高年级",
    "mode": "批改打分润色",
    "originalContent": "今天我去公园玩，看到了很多花。花儿很漂亮，有红的、黄的、紫的。",
    "title": "快乐的一天"
  }')

http_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | head -n-1)

if [ "$http_code" = "200" ]; then
    echo -e "${GREEN}✅ 提交作文成功${NC}"
    composition_id=$(echo "$body" | grep -o '"compositionId":[0-9]*' | grep -o '[0-9]*')
    echo "作文ID: $composition_id"
    echo "响应: $body"
else
    echo -e "${RED}❌ 提交作文失败 (HTTP $http_code)${NC}"
    echo "响应: $body"
fi

# 测试获取作文列表
echo -e "\n3. 测试获取作文列表..."
response=$(curl -s -w "\n%{http_code}" "$BASE_URL/mini/api/composition/list/1?pageNum=1&pageSize=10")
http_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | head -n-1)

if [ "$http_code" = "200" ]; then
    echo -e "${GREEN}✅ 获取列表成功${NC}"
    echo "响应: $body"
else
    echo -e "${RED}❌ 获取列表失败 (HTTP $http_code)${NC}"
fi

# 测试用户统计
echo -e "\n4. 测试用户统计..."
response=$(curl -s -w "\n%{http_code}" "$BASE_URL/mini/api/stats/user/1")
http_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | head -n-1)

if [ "$http_code" = "200" ]; then
    echo -e "${GREEN}✅ 获取统计成功${NC}"
    echo "响应: $body"
else
    echo -e "${RED}❌ 获取统计失败 (HTTP $http_code)${NC}"
fi

echo -e "\n==========================="
echo -e "${GREEN}测试完成！${NC}"
echo "======================"
