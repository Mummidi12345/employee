# Terraform extension (AWS)
Use this folder as a separate infrastructure exercise after the application works locally.
Recommended next step: provision an EC2 Linux instance or EKS cluster using Terraform, then configure
Jenkins credentials/kubeconfig securely. Do not commit AWS keys, kubeconfig, state files, or tfvars.
For your first run, use a remote S3 backend with state locking supported by your Terraform version,
and run: terraform fmt, terraform init, terraform validate, terraform plan.
