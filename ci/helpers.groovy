def runNpmAudit(String level = 'high') {
    echo "Auditing Node dependencies at level: ${level}"
    sh "npm audit --audit-level=${level}"
}

return this