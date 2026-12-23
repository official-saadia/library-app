#!/bin/bash
set -e
dnf install -y java-17-amazon-corretto-headless
mkdir -p /opt/library
aws s3 cp s3://library-deploy-<account_id>/library-app.jar /opt/library/library-app.jar
cat > /etc/systemd/system/library.service <<'EOF'
[Unit]
Description=Library app
After=network.target

[Service]
User=ec2-user
ExecStart=/usr/bin/java -jar /opt/library/library-app.jar
Restart=always
Environment=AWS_REGION=ap-southeast-2

[Install]
WantedBy=multi-user.target
EOF
chown -R ec2-user:ec2-user /opt/library
systemctl daemon-reload
systemctl enable --now library