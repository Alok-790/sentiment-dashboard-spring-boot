document.addEventListener('DOMContentLoaded', function() {
    const textInput = document.getElementById('textInput');
    const analyzeBtn = document.getElementById('analyzeBtn');
    const historyBtn = document.getElementById('historyBtn');
    const resultsDiv = document.getElementById('results');
    const resultCard = document.getElementById('result-card');
    const analyzedTextSpan = document.getElementById('analyzedText');
    const polarityP = document.getElementById('polarity');
    const subjectivityP = document.getElementById('subjectivity');
    const polarityLabel = document.getElementById('polarity-label');
    const subjectivityLabel = document.getElementById('subjectivity-label');
    const errorMessageDiv = document.getElementById('error-message');
    const buttonText = document.getElementById('button-text');
    const spinner = document.getElementById('spinner');
    const historySection = document.getElementById('history-section');
    const historyTableBody = document.getElementById('history-table-body');
    const prevPageBtn = document.getElementById('prev-page');
    const nextPageBtn = document.getElementById('next-page');
    const pageInfoSpan = document.getElementById('page-info');

    let currentPage = 0;
    const pageSize = 5;

    analyzeBtn.addEventListener('click', handleAnalysis);
    historyBtn.addEventListener('click', toggleHistoryView);
    prevPageBtn.addEventListener('click', () => changePage(-1));
    nextPageBtn.addEventListener('click', () => changePage(1));

    async function handleAnalysis() {
        const text = textInput.value;
        if (!text.trim()) {
            alert('Please enter some text to analyze.');
            return;
        }
        setLoading(true);
        resultsDiv.classList.add('hidden');
        errorMessageDiv.classList.add('hidden');

        try {
            const response = await fetch('/api/sentiment/analyze', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ text }),
            });

            if (response.ok) {
                const data = await response.json();
                displayResults(data);
            } else {
                const errorData = await response.json();
                throw new Error(errorData.message || 'An unknown server error occurred.');
            }

        } catch (error) {
            displayError(error.message);
        } finally {
            setLoading(false);
        }
    }

    async function fetchHistory(page) {
        try {
            const response = await fetch(`/api/sentiment/history?page=${page}&size=${pageSize}`);
            if (!response.ok) {
                throw new Error('Could not fetch history.');
            }
            const data = await response.json();
            renderHistory(data);
        } catch (error) {
            historyTableBody.innerHTML = `<tr><td colspan="4" class="text-center text-red-300 py-4">${error.message}</td></tr>`;
        }
    }

    function renderHistory(pageData) {
        historyTableBody.innerHTML = '';
        if(pageData.content.length === 0) {
             historyTableBody.innerHTML = `<tr><td colspan="4" class="text-center text-white/70 py-4">No history found.</td></tr>`;
        } else {
            pageData.content.forEach(item => {
                const row = document.createElement('tr');
                row.className = 'border-b border-white/20';
                const formattedDate = new Date(item.analyzedAt).toLocaleString();
                row.innerHTML = `
                    <td class="px-6 py-4 whitespace-normal text-sm text-white">${item.text}</td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-white/80">${item.polarity.toFixed(2)}</td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-white/80">${item.subjectivity.toFixed(2)}</td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-white/80">${formattedDate}</td>
                `;
                historyTableBody.appendChild(row);
            });
        }

        pageInfoSpan.textContent = `Page ${pageData.number + 1} of ${pageData.totalPages}`;
        prevPageBtn.disabled = pageData.first;
        nextPageBtn.disabled = pageData.last;
    }

    function toggleHistoryView() {
        const isHidden = historySection.classList.contains('hidden');
        if (isHidden) {
            currentPage = 0;
            fetchHistory(currentPage);
            historySection.classList.remove('hidden');
            historyBtn.textContent = 'Hide History';
        } else {
            historySection.classList.add('hidden');
            historyBtn.textContent = 'View History';
        }
    }

    function changePage(direction) {
        currentPage += direction;
        fetchHistory(currentPage);
    }

    function setLoading(isLoading) {
        buttonText.textContent = isLoading ? 'Analyzing...' : 'Analyze Text';
        spinner.classList.toggle('hidden', !isLoading);
        analyzeBtn.disabled = isLoading;
        analyzeBtn.classList.toggle('opacity-50', isLoading);
        analyzeBtn.classList.toggle('cursor-not-allowed', isLoading);
    }

    function displayResults(data) {
        errorMessageDiv.classList.add('hidden');
        analyzedTextSpan.textContent = data.text;
        polarityP.textContent = data.polarity.toFixed(2);
        subjectivityP.textContent = data.subjectivity.toFixed(2);

        if (data.polarity > 0.2) {
            polarityLabel.textContent = 'Positive';
            polarityP.className = 'text-3xl font-bold text-green-300';
        } else if (data.polarity < -0.2) {
            polarityLabel.textContent = 'Negative';
            polarityP.className = 'text-3xl font-bold text-red-300';
        } else {
            polarityLabel.textContent = 'Neutral';
            polarityP.className = 'text-3xl font-bold text-white';
        }
        subjectivityLabel.textContent = data.subjectivity > 0.5 ? 'Subjective' : 'Objective';
        resultsDiv.classList.remove('hidden');
        setTimeout(() => resultCard.classList.remove('scale-95', 'opacity-0'), 100);
    }

    function displayError(message) {
        resultsDiv.classList.add('hidden');
        errorMessageDiv.textContent = "Error: " + message;
        errorMessageDiv.classList.remove('hidden');
    }
});