// =====================================================
// 电商数据管理系统 - Jenkins Pipeline
// 完整CI/CD流水线配置
// =====================================================

pipeline {
    agent any
    
    // 环境变量
    environment {
        // 镜像仓库配置
        REGISTRY_URL = credentials('docker-registry-url')
        REGISTRY_CREDENTIALS = credentials('docker-registry-credentials')
        
        // 项目配置
        PROJECT_NAME = 'ecommerce'
        IMAGE_TAG = "${env.BUILD_NUMBER}"
        
        // SonarQube配置
        SONAR_HOST = credentials('sonarqube-host')
        SONAR_TOKEN = credentials('sonarqube-token')
        
        // 通知配置
        NOTIFY_EMAIL = 'devops@example.com'
    }
    
    // 构建选项
    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 60, unit: 'MINUTES')
        timestamps()
        disableConcurrentBuilds()
    }
    
    // 触发器
    triggers {
        pollSCM('H/5 * * * *')  // 每5分钟检查一次代码变更
        githubPush()             // GitHub webhook触发
    }
    
    // 构建参数
    parameters {
        choice(name: 'ENVIRONMENT', choices: ['development', 'staging', 'production'], description: '部署环境')
        booleanParam(name: 'SKIP_TESTS', defaultValue: false, description: '跳过测试')
        booleanParam(name: 'PUSH_IMAGE', defaultValue: true, description: '推送镜像到仓库')
    }
    
    stages {
        // =====================================================
        // 阶段1: 检出代码
        // =====================================================
        stage('Checkout') {
            steps {
                echo '📥 Checking out source code...'
                checkout scm
                
                script {
                    // 获取Git信息
                    env.GIT_COMMIT_SHORT = sh(script: 'git rev-parse --short HEAD', returnStdout: true).trim()
                    env.GIT_BRANCH_NAME = sh(script: 'git rev-parse --abbrev-ref HEAD', returnStdout: true).trim()
                    env.GIT_COMMIT_MSG = sh(script: 'git log -1 --pretty=%B', returnStdout: true).trim()
                }
                
                echo "Branch: ${env.GIT_BRANCH_NAME}"
                echo "Commit: ${env.GIT_COMMIT_SHORT}"
            }
        }
        
        // =====================================================
        // 阶段2: 代码质量分析
        // =====================================================
        stage('Code Quality') {
            when {
                expression { !params.SKIP_TESTS }
            }
            steps {
                echo '🔍 Running code quality analysis...'
                dir('backend') {
                    sh '''
                        mvn sonar:sonar \
                            -Dsonar.host.url=${SONAR_HOST} \
                            -Dsonar.login=${SONAR_TOKEN} \
                            -Dsonar.projectKey=${PROJECT_NAME}-backend \
                            -Dsonar.projectName="${PROJECT_NAME} Backend"
                    '''
                }
            }
        }
        
        // =====================================================
        // 阶段3: 单元测试
        // =====================================================
        stage('Unit Tests') {
            when {
                expression { !params.SKIP_TESTS }
            }
            steps {
                echo '🧪 Running unit tests...'
                dir('backend') {
                    sh 'mvn test -B'
                }
            }
            post {
                always {
                    // 收集测试报告
                    junit 'backend/target/surefire-reports/*.xml'
                    
                    // 收集代码覆盖率报告
                    jacoco(
                        execPattern: 'backend/target/*.exec',
                        classPattern: 'backend/target/classes',
                        sourcePattern: 'backend/src/main/java',
                        exclusionPattern: 'backend/src/test*'
                    )
                }
            }
        }
        
        // =====================================================
        // 阶段4: 构建后端镜像
        // =====================================================
        stage('Build Backend Image') {
            steps {
                echo '🔨 Building backend Docker image...'
                dir('backend') {
                    script {
                        def backendImage = docker.build(
                            "${REGISTRY_URL}/${PROJECT_NAME}-backend:${IMAGE_TAG}",
                            "--build-arg BUILD_DATE=\$(date -u +'%Y-%m-%dT%H:%M:%SZ') ."
                        )
                        env.BACKEND_IMAGE = backendImage.id
                    }
                }
            }
        }
        
        // =====================================================
        // 阶段5: 构建前端镜像
        // =====================================================
        stage('Build Frontend Image') {
            steps {
                echo '🔨 Building frontend Docker image...'
                dir('frontend') {
                    script {
                        def frontendImage = docker.build(
                            "${REGISTRY_URL}/${PROJECT_NAME}-frontend:${IMAGE_TAG}",
                            "."
                        )
                        env.FRONTEND_IMAGE = frontendImage.id
                    }
                }
            }
        }
        
        // =====================================================
        // 阶段6: 构建数据库镜像
        // =====================================================
        stage('Build Database Image') {
            steps {
                echo '🔨 Building database Docker image...'
                dir('database') {
                    script {
                        def databaseImage = docker.build(
                            "${REGISTRY_URL}/${PROJECT_NAME}-database:${IMAGE_TAG}",
                            "."
                        )
                        env.DATABASE_IMAGE = databaseImage.id
                    }
                }
            }
        }
        
        // =====================================================
        // 阶段7: 集成测试
        // =====================================================
        stage('Integration Tests') {
            when {
                expression { !params.SKIP_TESTS }
            }
            steps {
                echo '🔗 Running integration tests...'
                script {
                    // 使用Docker Compose启动测试环境
                    sh '''
                        docker-compose -f docker-compose.yml -f docker-compose.test.yml up -d
                        
                        # 等待服务就绪
                        sleep 60
                        
                        # 运行集成测试
                        curl -f http://localhost:8080/api/actuator/health || exit 1
                        curl -f http://localhost/health || exit 1
                        
                        # 停止测试环境
                        docker-compose -f docker-compose.yml -f docker-compose.test.yml down
                    '''
                }
            }
        }
        
        // =====================================================
        // 阶段8: 推送镜像
        // =====================================================
        stage('Push Images') {
            when {
                expression { params.PUSH_IMAGE }
            }
            steps {
                echo '📤 Pushing Docker images to registry...'
                script {
                    docker.withRegistry("https://${REGISTRY_URL}", 'docker-registry-credentials') {
                        // 推送后端镜像
                        sh "docker push ${REGISTRY_URL}/${PROJECT_NAME}-backend:${IMAGE_TAG}"
                        sh "docker tag ${REGISTRY_URL}/${PROJECT_NAME}-backend:${IMAGE_TAG} ${REGISTRY_URL}/${PROJECT_NAME}-backend:latest"
                        sh "docker push ${REGISTRY_URL}/${PROJECT_NAME}-backend:latest"
                        
                        // 推送前端镜像
                        sh "docker push ${REGISTRY_URL}/${PROJECT_NAME}-frontend:${IMAGE_TAG}"
                        sh "docker tag ${REGISTRY_URL}/${PROJECT_NAME}-frontend:${IMAGE_TAG} ${REGISTRY_URL}/${PROJECT_NAME}-frontend:latest"
                        sh "docker push ${REGISTRY_URL}/${PROJECT_NAME}-frontend:latest"
                        
                        // 推送数据库镜像
                        sh "docker push ${REGISTRY_URL}/${PROJECT_NAME}-database:${IMAGE_TAG}"
                        sh "docker tag ${REGISTRY_URL}/${PROJECT_NAME}-database:${IMAGE_TAG} ${REGISTRY_URL}/${PROJECT_NAME}-database:latest"
                        sh "docker push ${REGISTRY_URL}/${PROJECT_NAME}-database:latest"
                    }
                }
            }
        }
        
        // =====================================================
        // 阶段9: 部署到开发环境
        // =====================================================
        stage('Deploy to Development') {
            when {
                expression { params.ENVIRONMENT == 'development' }
            }
            steps {
                echo '🚀 Deploying to development environment...'
                script {
                    sh '''
                        cd k8s/overlays/development
                        kustomize edit set image \
                            backend=${REGISTRY_URL}/${PROJECT_NAME}-backend:${IMAGE_TAG} \
                            frontend=${REGISTRY_URL}/${PROJECT_NAME}-frontend:${IMAGE_TAG}
                        kubectl apply -k .
                    '''
                }
            }
        }
        
        // =====================================================
        // 阶段10: 部署到生产环境
        // =====================================================
        stage('Deploy to Production') {
            when {
                expression { params.ENVIRONMENT == 'production' }
            }
            steps {
                echo '🚀 Deploying to production environment...'
                
                // 生产环境部署需要手动确认
                input message: '确认部署到生产环境?', ok: '部署'
                
                script {
                    sh '''
                        cd k8s/overlays/production
                        kustomize edit set image \
                            backend=${REGISTRY_URL}/${PROJECT_NAME}-backend:${IMAGE_TAG} \
                            frontend=${REGISTRY_URL}/${PROJECT_NAME}-frontend:${IMAGE_TAG}
                        kubectl apply -k .
                    '''
                }
            }
        }
    }
    
    // 后处理
    post {
        always {
            echo '🧹 Cleaning up...'
            cleanWs()
            
            // 清理未使用的Docker镜像
            sh 'docker system prune -f || true'
        }
        
        success {
            echo '✅ Pipeline completed successfully!'
            emailext(
                subject: "✅ Jenkins构建成功: ${PROJECT_NAME} #${BUILD_NUMBER}",
                body: """
                    <h2>构建成功</h2>
                    <p>项目: ${PROJECT_NAME}</p>
                    <p>分支: ${env.GIT_BRANCH_NAME}</p>
                    <p>提交: ${env.GIT_COMMIT_SHORT}</p>
                    <p>提交信息: ${env.GIT_COMMIT_MSG}</p>
                    <p>构建号: ${BUILD_NUMBER}</p>
                    <p>查看详情: <a href="${BUILD_URL}">${BUILD_URL}</a></p>
                """,
                to: "${NOTIFY_EMAIL}",
                mimeType: 'text/html'
            )
        }
        
        failure {
            echo '❌ Pipeline failed!'
            emailext(
                subject: "❌ Jenkins构建失败: ${PROJECT_NAME} #${BUILD_NUMBER}",
                body: """
                    <h2>构建失败</h2>
                    <p>项目: ${PROJECT_NAME}</p>
                    <p>分支: ${env.GIT_BRANCH_NAME}</p>
                    <p>提交: ${env.GIT_COMMIT_SHORT}</p>
                    <p>查看详情: <a href="${BUILD_URL}">${BUILD_URL}</a></p>
                    <p>查看控制台输出: <a href="${BUILD_URL}console">${BUILD_URL}console</a></p>
                """,
                to: "${NOTIFY_EMAIL}",
                mimeType: 'text/html'
            )
        }
    }
}
