#!/bin/bash

echo "============"
echo "作文批改小程序 - 一键部署脚本"
echo "========================"

# 检查MySQL是否运行
echo "1. 检查MySQL服务..."
if ! command -v mysql &> /dev/null; then
    echo "❌ MySQL未安装，请先安装MySQL"
    exit 1
fi

# 检查数据库连接
echo "2. 检查数据库连接..."
read -p "请输入MySQL用户名 [root]: " DB_USER
DB_USER=${DB_USER:-root}

read -sp "请输入MySQL密码: " DB_PASS
echo ""

read -p "请输入数据库名 [ry-vue]: " DB_NAME
DB_NAME=${DB_NAME:-ry-vue}

# 测试连接
mysql -u"$DB_USER" -p"$DB_PASS" -e "SELECT 1" &> /dev/null
if [ $? -ne 0 ]; then
    echo "❌ 数据库连接失败，请检查用户名和密码"
    exit 1
fi
echo "✅ 数据库连接成功"

# 创建数据库（如果不存在）
echo "3. 初始化数据库..."
mysql -u"$DB_USER" -p"$DB_PASS" -e "CREATE DATABASE IF NOT EXISTS \`$DB_NAME\` DEFAULT CHARACTER SET utf8mb4;" 2>/dev/null

# 导入表结构
echo "4. 导入作文批改表结构..."
mysql -u"$DB_USER" -p"$DB_PASS" "$DB_NAME" < sql/composition.sql
if [ $? -eq 0 ]; then
    echo "✅ 表结构导入成功"
else
    echo "❌ 表结构导入失败"
    exit 1
fi

# 配置数据库连接
echo "5. 配置数据库连接..."
sed -i.bak "s/username: root/username: $DB_USER/" ruoyi-admin/src/main/resources/application-druid.yml
sed -i.bak "s/password: password/password: $DB_PASS/" ruoyi-admin/src/main/resources/application-druid.yml
sed -i.bak "s/ry-vue/$DB_NAME/" ruoyi-admin/src/main/resources/application-druid.yml
echo "✅ 数据库配置完成"

# 配置Claude API
echo "6. 配置Claude API..."
read -p "请输入Claude API Key (留空跳过): " CLAUDE_KEY
if [ -n "$CLAUDE_KEY" ]; then
    export CLAUDE_API_KEY="$CLAUDE_KEY"
    echo "export CLAUDE_API_KEY='$CLAUDE_KEY'" >> ~/.bashrc
    echo "✅ Claude API Key已配置"
else
    echo "⚠️  跳过Claude API配置，请稍后手动配置"
fi

# 编译项目
echo "7. 编译项目..."
if command -v mvn &> /dev/null; then
    mvn clean install -DskipTests
    if [ $? -eq 0 ]; then
        echo "✅ 项目编译成功"
    else
        echo "❌ 项目编译失败"
        exit 1
    fi
else
    echo "⚠️  Maven未安装，跳过编译"
fi

echo ""
echo "============================="
echo "✅ 部署完成！"
echo "======================"
echo ""
echo "启动项目:"
echo "  cd ruoyi-admin"
echo "  mvn spring-boot:run"
echo ""
echo "或使用启动脚本:"
echo "  ./ry.sh"
echo ""
echo "测试接口:"
echo "  curl http://localhost:8080/mini/api/composition/health"
echo ""
echo "接口文档: doc/API.md"
echo "快速开始: doc/README.md"
echo ""
