output "vpc_id" {
  description = "FitZone VPC ID"
  value       = aws_vpc.fitzone_vpc.id
}

output "internet_gateway_id" {
  description = "FitZone Internet Gateway ID"
  value       = aws_internet_gateway.fitzone_igw.id
}

output "public_subnet_id" {
  description = "FitZone Public Subnet ID"
  value       = aws_subnet.fitzone_public_subnet.id
}

output "security_group_id" {
  description = "FitZone Security Group ID"
  value       = aws_security_group.fitzone_sg.id
}

output "ec2_instance_id" {
  description = "FitZone EC2 Instance ID"
  value       = aws_instance.fitzone_web_server.id
}

output "ec2_public_ip" {
  description = "FitZone EC2 Public IP"
  value       = aws_instance.fitzone_web_server.public_ip
}

output "ec2_public_dns" {
  description = "FitZone EC2 Public DNS"
  value       = aws_instance.fitzone_web_server.public_dns
}