terraform {
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

provider "aws" {
  region = "us-east-1"
}

# 1. VPC
resource "aws_vpc" "fitzone_vpc" {
  cidr_block           = "10.0.0.0/16"
  enable_dns_support   = true
  enable_dns_hostnames = true

  tags = {
    Name = "FitZone-VPC"
  }
}

# 2. Internet Gateway
resource "aws_internet_gateway" "fitzone_igw" {
  vpc_id = aws_vpc.fitzone_vpc.id

  tags = {
    Name = "FitZone-Internet-Gateway"
  }
}

# 3. Public Subnet
resource "aws_subnet" "fitzone_public_subnet" {
  vpc_id                  = aws_vpc.fitzone_vpc.id
  cidr_block              = "10.0.1.0/24"
  availability_zone       = "us-east-1a"
  map_public_ip_on_launch = true

  tags = {
    Name = "FitZone-Public-Subnet"
  }
}

# 4. Public Route Table
resource "aws_route_table" "fitzone_public_rt" {
  vpc_id = aws_vpc.fitzone_vpc.id

  route {
    cidr_block = "0.0.0.0/0"
    gateway_id = aws_internet_gateway.fitzone_igw.id
  }

  tags = {
    Name = "FitZone-Public-Route-Table"
  }
}

# 5. Route Table Association
resource "aws_route_table_association" "fitzone_public_rta" {
  subnet_id      = aws_subnet.fitzone_public_subnet.id
  route_table_id = aws_route_table.fitzone_public_rt.id
}

# 6. Security Group
resource "aws_security_group" "fitzone_sg" {
  name        = "FitZone-security-group"
  description = "Security group for FitZone web server"
  vpc_id      = aws_vpc.fitzone_vpc.id

  # SSH
  ingress {
    description = "SSH access"
    from_port   = 22
    to_port     = 22
    protocol    = "tcp"

    cidr_blocks = [
      var.allowed_ssh_cidr
    ]
  }

  # HTTP
  ingress {
    description = "HTTP access"
    from_port   = 80
    to_port     = 80
    protocol    = "tcp"

    cidr_blocks = [
      "0.0.0.0/0"
    ]
  }

  # HTTPS
  ingress {
    description = "HTTPS access"
    from_port   = 443
    to_port     = 443
    protocol    = "tcp"

    cidr_blocks = [
      "0.0.0.0/0"
    ]
  }

  # Outbound traffic
  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "FitZone-security-group"
  }
}

# 7. Get Amazon Linux 2023 AMI
data "aws_ami" "amazon_linux" {
  most_recent = true
  owners      = ["amazon"]

  filter {
    name   = "name"
    values = ["al2023-ami-*-x86_64"]
  }

  filter {
    name   = "virtualization-type"
    values = ["hvm"]
  }
}

# 8. EC2 Web Server
resource "aws_instance" "fitzone_web_server" {
  ami           = data.aws_ami.amazon_linux.id
  instance_type = "t3.micro"

  subnet_id = aws_subnet.fitzone_public_subnet.id

  vpc_security_group_ids = [
    aws_security_group.fitzone_sg.id
  ]

  key_name = var.key_name

  associate_public_ip_address = true

  user_data = <<-EOF
    #!/bin/bash
    dnf update -y
    dnf install -y httpd

    systemctl enable httpd
    systemctl start httpd

    echo "<h1>Welcome to FitZone Gym</h1>" > /var/www/html/index.html
    echo "<p>FitZone Web Server is running on AWS EC2.</p>" >> /var/www/html/index.html
  EOF

  tags = {
    Name = "FitZone-Web-Server"
  }
}