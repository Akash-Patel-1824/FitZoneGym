variable "allowed_ssh_cidr" {
  description = "Your public IP address for SSH access"
  type        = string
  default     = "49.204.117.105/32"
}

variable "key_name" {
  description = "Your existing AWS EC2 key pair name"
  type        = string
}