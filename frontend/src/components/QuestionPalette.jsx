import React from 'react';

export default function QuestionPalette({ questions, currentIndex, answers, onSelect }) {
  const answeredCount = questions.filter((q) => Boolean(answers[q.id])).length;
  const unansweredCount = questions.length - answeredCount;

  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
      <div className="mb-3 flex items-center justify-between">
        <h3 className="text-sm font-bold text-navy-900">Question Palette</h3>
        <span className="rounded-full bg-skyaccent-50 px-2.5 py-0.5 text-xs font-semibold text-navy-700">
          {answeredCount}/{questions.length}
        </span>
      </div>

      <div className="grid grid-cols-5 gap-2">
        {questions.map((q, idx) => {
          const isCurrent = idx === currentIndex;
          const isAnswered = Boolean(answers[q.id]);

          let classes =
            'flex h-10 w-full items-center justify-center rounded-lg border text-sm font-semibold transition focus:outline-none focus:ring-2 focus:ring-gold-400';

          if (isCurrent) {
            classes += ' border-gold-500 bg-navy-900 text-gold-300 shadow-sm ring-2 ring-gold-400/60';
          } else if (isAnswered) {
            classes += ' border-emerald-500 bg-emerald-50 text-emerald-800 hover:bg-emerald-100';
          } else {
            classes += ' border-amber-300 bg-amber-50 text-amber-800 hover:bg-amber-100';
          }

          return (
            <button
              key={q.id}
              type="button"
              onClick={() => onSelect(idx)}
              className={classes}
              title={`Question ${q.questionNumber} (${isAnswered ? 'Answered' : 'Unanswered'})`}
            >
              {q.questionNumber}
            </button>
          );
        })}
      </div>

      <div className="mt-4 space-y-2 border-t border-slate-100 pt-3 text-xs text-slate-600">
        <div className="flex items-center justify-between">
          <span className="inline-flex items-center gap-2">
            <span className="h-3 w-3 rounded border border-emerald-500 bg-emerald-100" />
            Answered
          </span>
          <span className="font-semibold text-emerald-700">{answeredCount}</span>
        </div>
        <div className="flex items-center justify-between">
          <span className="inline-flex items-center gap-2">
            <span className="h-3 w-3 rounded border border-amber-300 bg-amber-50" />
            Unanswered
          </span>
          <span className="font-semibold text-amber-700">{unansweredCount}</span>
        </div>
        <div className="flex items-center justify-between">
          <span className="inline-flex items-center gap-2">
            <span className="h-3 w-3 rounded border border-gold-500 bg-navy-900" />
            Current Question
          </span>
          <span className="font-semibold text-navy-900">#{questions[currentIndex]?.questionNumber}</span>
        </div>
      </div>
    </div>
  );
}
